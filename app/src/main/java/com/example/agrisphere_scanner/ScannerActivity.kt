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
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(this, "¡Necesitamos la cámara para leer los QRs!", Toast.LENGTH_LONG).show()
            }
        }
    private lateinit var tokenSesion: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)

        val sharedPreferences =
            getSharedPreferences(
                "SesionUsuario",
                MODE_PRIVATE
            )

        val rolUsuario =
            sharedPreferences.getString(
                "ROL_USUARIO",
                ""
            ) ?: ""

        val token =
            sharedPreferences.getString(
                "TOKEN_JWT",
                null
            )

        if (
            rolUsuario != "OFICINA" &&
            rolUsuario != "JEFE_AREA"
        ) {

            Toast.makeText(
                this,
                "No tienes permiso para escanear trabajadores",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        if (token.isNullOrBlank()) {

            Toast.makeText(
                this,
                "No se encontró una sesión válida",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        tokenSesion = token

        viewFinder = findViewById(R.id.viewFinder)
        cameraExecutor = Executors.newSingleThreadExecutor()

        // Revisa si ya tiene permiso, si no, lo solicita
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Se enciende la cámara y la muestra en pantalla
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

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: ImageProxy) {

        val mediaImage = imageProxy.image

        if (mediaImage != null && isScanning) {

            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->

                    for (barcode in barcodes) {

                        val valorDelQR = barcode.rawValue

                        if (valorDelQR != null && isScanning) {

                            // Evitar múltiples peticiones del mismo escaneo
                            isScanning = false

                            lifecycleScope.launch(Dispatchers.IO) {

                                try {

                                    // =====================================
                                    // 04 - VALIDAR QR
                                    // =====================================
                                    val requestQr =
                                        EscanerRequest(
                                            qr_string = valorDelQR
                                        )

                                    val responseQr =
                                        RetrofitClient.apiService
                                            .validarQr(
                                                token = "Bearer $tokenSesion",
                                                request = requestQr
                                            )

                                    if (!responseQr.isSuccessful) {

                                        val error =
                                            responseQr.errorBody()?.string()

                                        withContext(Dispatchers.Main) {

                                            Toast.makeText(
                                                this@ScannerActivity,
                                                "Error ${responseQr.code()}: $error",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            reactivarEscaner()
                                        }

                                        return@launch
                                    }

                                    val resultado =
                                        responseQr.body()

                                    if (resultado == null) {

                                        withContext(Dispatchers.Main) {

                                            Toast.makeText(
                                                this@ScannerActivity,
                                                "Respuesta inválida del servidor",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            reactivarEscaner()
                                        }

                                        return@launch
                                    }

                                    // =====================================
                                    // QR DENEGADO
                                    // =====================================
                                    if (!resultado.acceso) {

                                        withContext(Dispatchers.Main) {

                                            Toast.makeText(
                                                this@ScannerActivity,
                                                "Acceso denegado\n${resultado.mensaje}",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            reactivarEscaner()
                                        }

                                        return@launch
                                    }

                                    val nombre =
                                        resultado.nombre ?: "Trabajador"

                                    // El QR tiene formato:
                                    // usr_2:timestamp_...:sig_...
                                    val usuarioId =
                                        valorDelQR
                                            .substringAfter("usr_")
                                            .substringBefore(":")
                                            .toIntOrNull()

                                    if (usuarioId == null) {

                                        withContext(Dispatchers.Main) {

                                            Toast.makeText(
                                                this@ScannerActivity,
                                                "QR válido, pero no se pudo obtener el ID del usuario",
                                                Toast.LENGTH_LONG
                                            ).show()

                                            reactivarEscaner()
                                        }

                                        return@launch
                                    }

                                    // =====================================
                                    // 16 - REGISTRAR ASISTENCIA
                                    // =====================================
                                    val requestAsistencia =
                                        AsistenciaRequest(
                                            worker_id = usuarioId
                                        )

                                    val responseAsistencia =
                                        RetrofitClient.apiService
                                            .registrarAsistencia(
                                                token = "Bearer $tokenSesion",
                                                request = requestAsistencia
                                            )

                                    val estadoAsistencia =
                                        if (
                                            responseAsistencia.isSuccessful &&
                                            responseAsistencia.body() != null
                                        ) {
                                            responseAsistencia.body()!!.data.status
                                        } else {
                                            "No registrado"
                                        }

                                    // =====================================
                                    // 05 - CONSULTAR ASIGNACIONES
                                    // =====================================
                                    val responseAsignaciones =
                                        RetrofitClient.apiService
                                            .obtenerAsignaciones(
                                                token = "Bearer $tokenSesion",
                                                usuarioId = usuarioId
                                            )

                                    val zonas =
                                        if (
                                            responseAsignaciones.isSuccessful &&
                                            responseAsignaciones.body() != null
                                        ) {

                                            val datosAsignaciones =
                                                responseAsignaciones.body()!!

                                            if (
                                                datosAsignaciones
                                                    .asignaciones
                                                    .isNotEmpty()
                                            ) {

                                                datosAsignaciones
                                                    .asignaciones
                                                    .joinToString(
                                                        separator = "\n"
                                                    ) { zona ->

                                                        "• ${zona.nombre}"
                                                    }

                                            } else {

                                                "Sin asignaciones"
                                            }

                                        } else {

                                            "No se pudieron consultar las asignaciones"
                                        }

                                    // =====================================
                                    // MOSTRAR RESULTADO COMPLETO
                                    // =====================================
                                    withContext(Dispatchers.Main) {

                                        Toast.makeText(
                                            this@ScannerActivity,
                                            "Acceso permitido · $nombre\n$estadoAsistencia",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        reactivarEscaner()
                                    }

                                } catch (e: Exception) {

                                    Log.e(
                                        "API_AGRISPHERE",
                                        "Error durante escaneo: ${e.message}",
                                        e
                                    )

                                    withContext(Dispatchers.Main) {

                                        Toast.makeText(
                                            this@ScannerActivity,
                                            "Error de red: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        reactivarEscaner()
                                    }
                                }
                            }
                        }
                    }
                }
                .addOnFailureListener { error ->

                    Log.e(
                        "Scanner",
                        "Error leyendo QR",
                        error
                    )
                }
                .addOnCompleteListener {

                    imageProxy.close()
                }

        } else {

            imageProxy.close()
        }
    }

    private fun reactivarEscaner() {

        viewFinder.postDelayed(
            {
                isScanning = true
            },
            3000
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}