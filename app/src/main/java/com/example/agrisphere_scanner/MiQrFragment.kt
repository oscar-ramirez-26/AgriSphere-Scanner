package com.example.agrisphere_scanner

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class MiQrFragment : Fragment() {

    private lateinit var ivQrTrabajador: ImageView
    private lateinit var tvEstadoQr: TextView
    private lateinit var btnActualizarQr: Button

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_mi_qr,
                container,
                false
            )

        ivQrTrabajador =
            view.findViewById(
                R.id.ivQrTrabajador
            )

        tvEstadoQr =
            view.findViewById(
                R.id.tvEstadoQr
            )

        btnActualizarQr =
            view.findViewById(
                R.id.btnActualizarQr
            )

        fusedLocationClient =
            LocationServices
                .getFusedLocationProviderClient(
                    requireActivity()
                )


        btnActualizarQr.setOnClickListener {

            viewLifecycleOwner
                .lifecycleScope
                .launch {

                    solicitarQr()
                }
        }


        iniciarRenovacionAutomatica()

        return view
    }


    // ==========================================
    // RENOVACIÓN AUTOMÁTICA
    // ==========================================

    private fun iniciarRenovacionAutomatica() {

        viewLifecycleOwner
            .lifecycleScope
            .launch {

                while (isActive) {

                    val tiempoEspera =
                        solicitarQr()

                    delay(tiempoEspera)
                }
            }
    }


    // ==========================================
    // SOLICITAR QR
    // ==========================================

    private suspend fun solicitarQr(): Long {

        val sharedPreferences =
            requireContext()
                .getSharedPreferences(
                    "SesionUsuario",
                    Context.MODE_PRIVATE
                )

        val token =
            sharedPreferences.getString(
                "TOKEN_JWT",
                null
            )


        if (token.isNullOrBlank()) {

            borrarQr()

            tvEstadoQr.text =
                "No se encontró una sesión activa"

            return 10000L
        }


        // Antes de llamar al backend,
        // obtener ubicación ACTUAL.
        tvEstadoQr.text =
            "Verificando ubicación..."


        val location =
            obtenerUbicacionActual()


        if (location == null) {

            borrarQr()

            tvEstadoQr.text =
                "No fue posible obtener tu ubicación precisa"

            return 10000L
        }


        try {

            tvEstadoQr.text =
                "Generando código..."


            val response =
                RetrofitClient
                    .apiService
                    .obtenerMiQr(
                        token = "Bearer $token",
                        latitud = location.latitude,
                        longitud = location.longitude
                    )


            if (
                response.isSuccessful &&
                response.body() != null
            ) {

                val qrData =
                    response.body()!!.data


                val bitmap =
                    generarQrBitmap(
                        qrData.qr_string_data
                    )


                ivQrTrabajador
                    .setImageBitmap(bitmap)


                tvEstadoQr.text =
                    "Válido por ${qrData.expires_in_seconds} segundos · renovación automática"


                // Renovar 10 segundos antes
                // de la expiración.
                val segundosParaRenovar =
                    (
                            qrData.expires_in_seconds - 10
                            ).coerceAtLeast(10)


                return segundosParaRenovar *
                        1000L

            } else {

                borrarQr()


                if (response.code() == 403) {

                    tvEstadoQr.text =
                        "Estás fuera de la zona autorizada. Acércate al invernadero para generar tu QR."

                    // Revisamos nuevamente en 10 segundos
                    // por si el trabajador regresa.
                    return 10000L
                }


                val error =
                    response
                        .errorBody()
                        ?.string()


                tvEstadoQr.text =
                    "No fue posible generar el QR"


                Toast.makeText(
                    requireContext(),
                    "Error ${response.code()}: $error",
                    Toast.LENGTH_LONG
                ).show()


                return 10000L
            }


        } catch (e: Exception) {

            borrarQr()

            tvEstadoQr.text =
                "Sin conexión con el servidor"


            Toast.makeText(
                requireContext(),
                "Error de red: ${e.message}",
                Toast.LENGTH_LONG
            ).show()


            return 10000L
        }
    }


    // ==========================================
    // OBTENER UBICACIÓN ACTUAL
    // ==========================================

    private suspend fun obtenerUbicacionActual():
            Location? {

        val permisoPreciso =
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED


        if (!permisoPreciso) {

            return null
        }


        return suspendCancellableCoroutine { continuation ->

            val cancellationToken =
                CancellationTokenSource()


            continuation.invokeOnCancellation {

                cancellationToken.cancel()
            }


            fusedLocationClient
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationToken.token
                )
                .addOnSuccessListener { location ->

                    if (continuation.isActive) {

                        continuation.resume(
                            location
                        )
                    }
                }
                .addOnFailureListener {

                    if (continuation.isActive) {

                        continuation.resume(
                            null
                        )
                    }
                }
        }
    }


    // ==========================================
    // BORRAR QR
    // ==========================================

    private fun borrarQr() {

        ivQrTrabajador
            .setImageDrawable(null)
    }


    // ==========================================
    // GENERAR BITMAP QR
    // ==========================================

    private fun generarQrBitmap(
        contenido: String
    ): Bitmap {

        val tamaño = 700


        val matriz =
            MultiFormatWriter()
                .encode(
                    contenido,
                    BarcodeFormat.QR_CODE,
                    tamaño,
                    tamaño
                )


        val bitmap =
            Bitmap.createBitmap(
                tamaño,
                tamaño,
                Bitmap.Config.ARGB_8888
            )


        for (x in 0 until tamaño) {

            for (y in 0 until tamaño) {

                bitmap.setPixel(
                    x,
                    y,
                    if (matriz[x, y]) {
                        Color.BLACK
                    } else {
                        Color.WHITE
                    }
                )
            }
        }


        return bitmap
    }
}