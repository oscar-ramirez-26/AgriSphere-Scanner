package com.example.agrisphere_scanner

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistorialFragment : Fragment() {

    private lateinit var rvListaAsistencias:
            RecyclerView
    private lateinit var tvTotalPersonalHoy: TextView
    private lateinit var tvRetardosHoy: TextView
    private lateinit var tvSinRegistroHoy: TextView


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_historial,
                container,
                false
            )

        rvListaAsistencias =
            view.findViewById(
                R.id.rvListaAsistencias
            )

        rvListaAsistencias.layoutManager =
            LinearLayoutManager(
                requireContext()
            )

        tvTotalPersonalHoy =
            view.findViewById(
                R.id.tvTotalPersonalHoy
            )

        tvRetardosHoy =
            view.findViewById(
                R.id.tvRetardosHoy
            )

        tvSinRegistroHoy =
            view.findViewById(
                R.id.tvSinRegistroHoy
            )

        cargarEmpleados()

        return view
    }


    private fun cargarEmpleados() {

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

            Toast.makeText(
                requireContext(),
                "No se encontró una sesión válida",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        viewLifecycleOwner
            .lifecycleScope
            .launch {

                try {

                    val response =
                        RetrofitClient
                            .apiService
                            .obtenerEmpleados(
                                "Bearer $token"
                            )

                    if (
                        response.isSuccessful &&
                        response.body() != null
                    ) {

                        val empleados =
                            response.body()!!.data

                        rvListaAsistencias.adapter =
                            EmpleadoAsistenciaAdapter(
                                empleados
                            ) { empleado ->

                                val fragment =
                                    AsistenciaIndividualFragment().apply {

                                        arguments =
                                            Bundle().apply {

                                                putInt(
                                                    "WORKER_ID",
                                                    empleado.id_empleado
                                                )

                                                putString(
                                                    "NOMBRE_EMPLEADO",
                                                    empleado.nombre_completo
                                                )

                                                putString(
                                                    "DEPARTAMENTO_EMPLEADO",
                                                    empleado.departamento
                                                        ?: empleado.rol
                                                )

                                                putString(
                                                    "ESTATUS_EMPLEADO",
                                                    empleado.estatus
                                                        ?: "Activo"
                                                )
                                            }
                                    }

                                parentFragmentManager
                                    .beginTransaction()
                                    .replace(
                                        R.id.contenedorFragmentos,
                                        fragment
                                    )
                                    .addToBackStack(null)
                                    .commit()
                            }

                        cargarResumenAsistencia(
                            token,
                            empleados
                        )


                        if (empleados.isEmpty()) {

                            Toast.makeText(
                                requireContext(),
                                "No hay trabajadores registrados",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else {

                        val error =
                            response.errorBody()
                                ?.string()

                        Toast.makeText(
                            requireContext(),
                            "Error ${response.code()}: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } catch (e: Exception) {

                    Log.e(
                        "AGRI_EMPLEADOS",
                        e.message ?: "Error"
                    )

                    Toast.makeText(
                        requireContext(),
                        "Error de conexión: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun cargarResumenAsistencia(
        token: String,
        empleados: List<EmpleadoResumen>
    ) {

        val fechaActual =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).format(Date())

        viewLifecycleOwner
            .lifecycleScope
            .launch {

                try {

                    val response =
                        RetrofitClient.apiService
                            .obtenerReporteAsistencia(
                                token = "Bearer $token",
                                fechaInicio = fechaActual,
                                fechaFin = fechaActual,
                                workerId = null
                            )

                    if (
                        response.isSuccessful &&
                        response.body() != null
                    ) {

                        val registros =
                            response.body()!!.data

                        val idsConRegistro =
                            registros
                                .map { it.worker_id }
                                .toSet()

                        val idsEmpleados =
                            empleados
                                .map { it.id_empleado }
                                .toSet()

                        val sinRegistro =
                            idsEmpleados
                                .minus(idsConRegistro)
                                .size

                        val retardos =
                            registros.count {
                                it.minutos_retardo > 0
                            }

                        tvTotalPersonalHoy.text =
                            empleados.size.toString()

                        tvRetardosHoy.text =
                            retardos.toString()

                        tvSinRegistroHoy.text =
                            sinRegistro.toString()

                    } else {

                        tvTotalPersonalHoy.text =
                            empleados.size.toString()

                        tvRetardosHoy.text = "--"
                        tvSinRegistroHoy.text = "--"
                    }

                } catch (e: Exception) {

                    tvTotalPersonalHoy.text =
                        empleados.size.toString()

                    tvRetardosHoy.text = "--"
                    tvSinRegistroHoy.text = "--"
                }
            }
    }
}