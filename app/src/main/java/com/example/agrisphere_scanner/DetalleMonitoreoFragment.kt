package com.example.agrisphere_scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class DetalleMonitoreoFragment : Fragment() {

    private var idReporte = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        idReporte =
            arguments?.getInt(ARG_ID_REPORTE) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_detalle_monitoreo,
                container,
                false
            )

        view.findViewById<MaterialButton>(
            R.id.btnVolverDetalleMonitoreo
        ).setOnClickListener {

            parentFragmentManager.popBackStack()
        }

        cargarDetalle(view)

        return view
    }

    private fun cargarDetalle(view: View) {

        viewLifecycleOwner.lifecycleScope.launch {

            val prefs =
                requireActivity().getSharedPreferences(
                    "SesionUsuario",
                    Context.MODE_PRIVATE
                )

            val token =
                prefs.getString(
                    "TOKEN_JWT",
                    ""
                ) ?: ""

            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerDetalleMonitoreo(
                            token = "Bearer $token",
                            idReporte = idReporte
                        )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    mostrarDetalle(
                        view,
                        response.body()!!.data
                    )

                } else {

                    Toast.makeText(
                        requireContext(),
                        "No se pudo cargar el reporte (${response.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                Toast.makeText(
                    requireContext(),
                    "Error al cargar reporte: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun mostrarDetalle(
        view: View,
        reporte: ReporteMonitoreoDetalleData
    ) {

        view.findViewById<TextView>(
            R.id.tvDetalleReporteTitulo
        ).text =
            "Reporte #${reporte.id_reporte}"

        view.findViewById<TextView>(
            R.id.tvDetalleFecha
        ).text =
            reporte.fecha_registro

        view.findViewById<TextView>(
            R.id.tvDetalleInvernadero
        ).text =
            "Invernadero #${reporte.id_invernadero}"

        view.findViewById<TextView>(
            R.id.tvDetalleUsuario
        ).text =
            "Registrado por ${reporte.nombre_usuario}"

        view.findViewById<TextView>(
            R.id.tvDetalleZonaSeccion
        ).text =
            "${reporte.zona} · Sección ${reporte.seccion}"

        view.findViewById<TextView>(
            R.id.tvDetalleTipo
        ).text =
            reporte.tipo_observacion

        view.findViewById<TextView>(
            R.id.tvDetalleEspecie
        ).text =
            reporte.especie_tipo

        view.findViewById<TextView>(
            R.id.tvDetalleNivel
        ).text =
            "Nivel: ${reporte.nivel_infestacion}"

        val temperatura =
            reporte.temperatura?.let {
                "$it °C"
            } ?: "Sin registro"

        val humedad =
            reporte.humedad?.let {
                "$it %"
            } ?: "Sin registro"

        view.findViewById<TextView>(
            R.id.tvDetalleClima
        ).text =
            "Temperatura: $temperatura\nHumedad: $humedad"

        view.findViewById<TextView>(
            R.id.tvDetalleNotas
        ).text =
            reporte.notas
                ?.takeIf { it.isNotBlank() }
                ?: "Sin comentarios"

        mostrarObservables(
            view,
            reporte.observables
        )

        mostrarFotos(
            view,
            reporte.evidencias
        )
    }

    private fun mostrarObservables(
        view: View,
        observables: List<ObservableDetalle>
    ) {

        val contenedor =
            view.findViewById<LinearLayout>(
                R.id.llDetalleObservables
            )

        contenedor.removeAllViews()

        if (observables.isEmpty()) {

            val texto =
                TextView(requireContext())

            texto.text =
                "Sin observables registrados"

            texto.textSize = 14f

            contenedor.addView(texto)

            return
        }

        observables.forEach { observable ->

            val texto =
                TextView(requireContext())

            texto.text =
                "• ${observable.punto_visible}: ${observable.cantidad}"

            texto.textSize = 14f

            texto.setPadding(
                0,
                dp(5),
                0,
                dp(5)
            )

            contenedor.addView(texto)
        }
    }

    private fun mostrarFotos(
        view: View,
        evidencias: List<EvidenciaDetalle>
    ) {

        val contenedor =
            view.findViewById<LinearLayout>(
                R.id.llDetalleFotos
            )

        val tvSinFotos =
            view.findViewById<TextView>(
                R.id.tvDetalleSinFotos
            )

        contenedor.removeAllViews()

        if (evidencias.isEmpty()) {

            tvSinFotos.visibility =
                View.VISIBLE

            return
        }

        tvSinFotos.visibility =
            View.GONE

        evidencias.forEach { evidencia ->

            val imagen =
                ImageView(requireContext())

            imagen.layoutParams =
                LinearLayout.LayoutParams(
                    dp(170),
                    dp(125)
                ).apply {

                    marginEnd =
                        dp(12)
                }

            imagen.scaleType =
                ImageView.ScaleType.CENTER_CROP

            imagen.setBackgroundColor(
                0xFFE5E7EB.toInt()
            )

            contenedor.addView(imagen)

            val urlFoto =
                RetrofitClient.BASE_URL
                    .trimEnd('/') +
                        evidencia.url_foto

            cargarImagen(
                imagen,
                urlFoto
            )
        }
    }

    private fun cargarImagen(
        imageView: ImageView,
        urlFoto: String
    ) {

        viewLifecycleOwner.lifecycleScope.launch {

            val bitmap =
                withContext(Dispatchers.IO) {

                    try {

                        val connection =
                            URL(urlFoto)
                                .openConnection()
                                    as HttpURLConnection

                        connection.connectTimeout =
                            7000

                        connection.readTimeout =
                            7000

                        connection.connect()

                        connection.inputStream.use {
                            BitmapFactory.decodeStream(it)
                        }

                    } catch (e: CancellationException) {

                        throw e

                    } catch (_: Exception) {

                        null
                    }
                }

            if (bitmap != null) {

                imageView.setImageBitmap(bitmap)

                imageView.setOnClickListener {

                    mostrarImagenGrande(
                        bitmap
                    )
                }

            } else {

                imageView.setImageResource(
                    android.R.drawable
                        .ic_menu_report_image
                )
            }
        }
    }

    private fun mostrarImagenGrande(
        bitmap: Bitmap
    ) {

        val imagen =
            ImageView(requireContext())

        imagen.setImageBitmap(bitmap)

        imagen.adjustViewBounds =
            true

        imagen.setPadding(
            dp(16),
            dp(16),
            dp(16),
            dp(16)
        )

        AlertDialog.Builder(
            requireContext()
        )
            .setView(imagen)
            .setPositiveButton(
                "Cerrar",
                null
            )
            .show()
    }

    private fun dp(valor: Int): Int {

        return (
                valor *
                        resources.displayMetrics.density
                ).toInt()
    }

    companion object {

        private const val ARG_ID_REPORTE =
            "ID_REPORTE"

        fun newInstance(
            idReporte: Int
        ): DetalleMonitoreoFragment {

            return DetalleMonitoreoFragment()
                .apply {

                    arguments =
                        Bundle().apply {

                            putInt(
                                ARG_ID_REPORTE,
                                idReporte
                            )
                        }
                }
        }
    }
}