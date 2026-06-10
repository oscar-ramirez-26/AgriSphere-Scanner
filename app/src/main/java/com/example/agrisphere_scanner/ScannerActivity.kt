package com.example.agrisphere_scanner

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScannerActivity : AppCompatActivity() {

    private lateinit var cameraExecutor: ExecutorService
    private lateinit var viewFinder: PreviewView
    private var isScanning = true

    // 1. EL CADENERO DE PERMISOS
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(this, "¡Necesitamos la cámara para leer los QRs!", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)

        viewFinder = findViewById(R.id.viewFinder)
        cameraExecutor = Executors.newSingleThreadExecutor()

        // 2. Revisa si ya tiene permiso, si no, lo solicita
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 3. Se enciende la cámara y la muestra en pantalla
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // Configuración de la vista en vivo
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(viewFinder.surfaceProvider)
                }

            // Configuramos el ML Kit para que analice cada cuadro del video
            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        processImageProxy(imageProxy)
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageAnalyzer
                )
            } catch (exc: Exception) {
                Log.e("Scanner", "Error al iniciar la cámara", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    // 4. La IA de MLKit busca el QR
    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null && isScanning) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        val valorDelQR = barcode.rawValue

                        if (valorDelQR != null && isScanning) {
                            // Se pausa el escáner tras encontrar el QR para no saturar
                            isScanning = false

                            // Convertimos el texto del QR a número (worker_id)
                            val workerId = valorDelQR.toIntOrNull()

                            if (workerId != null) {
                                // Hacemos el disparo a FastAPI en segundo plano
                                lifecycleScope.launch(Dispatchers.IO) {
                                    try {
                                        val request = AsistenciaRequest(worker_id = workerId)
                                        val response = RetrofitClient.apiService.registrarAsistencia(request)

                                        withContext(Dispatchers.Main) {
                                            if (response.isSuccessful) {
                                                // Si la respuesta del servidor es exitosa
                                                val mensajeServer = response.body()?.message ?: "Guardado"
                                                Toast.makeText(this@ScannerActivity, "$mensajeServer", Toast.LENGTH_LONG).show()
                                            } else {
                                                // Si el servidor marca error
                                                Toast.makeText(this@ScannerActivity, "No se pudo guardar", Toast.LENGTH_LONG).show()
                                            }
                                            // Se reactiva la cámara tras 3 segundos
                                            viewFinder.postDelayed({ isScanning = true }, 3000)
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            Toast.makeText(this@ScannerActivity, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                                            viewFinder.postDelayed({ isScanning = true }, 3000)
                                        }
                                    }
                                }
                            } else {
                                // Si el QR no contiene un id válido
                                Toast.makeText(this@ScannerActivity, "QR Inválido", Toast.LENGTH_SHORT).show()
                                viewFinder.postDelayed({ isScanning = true }, 2000)
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    // Si no lee nada, ignora y continúa
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}