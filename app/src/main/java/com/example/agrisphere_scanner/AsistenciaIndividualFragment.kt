package com.example.agrisphere_scanner

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import android.widget.TextView

class AsistenciaIndividualFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =
            inflater.inflate(
                R.layout.fragment_asistencia_individual,
                container,
                false
            )

        val rvRegistrosIndividuales =
            view.findViewById<RecyclerView>(
                R.id.rvRegistrosIndividuales
            )

        val btnRegistrarPermiso =
            view.findViewById<Button>(
                R.id.btnRegistrarPermiso
            )

        rvRegistrosIndividuales.layoutManager =
            LinearLayoutManager(requireContext())

        val workerId =
            arguments?.getInt(
                "WORKER_ID",
                -1
            ) ?: -1

        val nombreEmpleado =
            arguments?.getString(
                "NOMBRE_EMPLEADO"
            ) ?: "Empleado"

        val departamentoEmpleado =
            arguments?.getString(
                "DEPARTAMENTO_EMPLEADO"
            ) ?: "Área no asignada"

        val estatusEmpleado =
            arguments?.getString(
                "ESTATUS_EMPLEADO"
            ) ?: "Activo"


        if (workerId <= 0) {

            Toast.makeText(
                requireContext(),
                "No se recibió un trabajador válido",
                Toast.LENGTH_SHORT
            ).show()

            parentFragmentManager
                .popBackStack()

            return view
        }

        val tvNombreEmpleado =
            view.findViewById<TextView>(
                R.id.tvNombreEmpleadoDetalle
            )

        val tvEstadoEmpleado =
            view.findViewById<TextView>(
                R.id.tvEstadoEmpleadoDetalle
            )

        val tvInfoEmpleado =
            view.findViewById<TextView>(
                R.id.tvInfoEmpleadoDetalle
            )

        val tvHorasHoy =
            view.findViewById<TextView>(
                R.id.tvHorasHoy
            )

        val tvRetardoHoy =
            view.findViewById<TextView>(
                R.id.tvRetardoHoy
            )

        val tvHorasExtraHoy =
            view.findViewById<TextView>(
                R.id.tvHorasExtraHoy
            )

        val tvSalidaAnticipadaHoy =
            view.findViewById<TextView>(
                R.id.tvSalidaAnticipadaHoy
            )

        tvNombreEmpleado.text =
            nombreEmpleado

        tvEstadoEmpleado.text =
            estatusEmpleado.uppercase()

        tvInfoEmpleado.text =
            "ID: $workerId | $departamentoEmpleado"

        btnRegistrarPermiso.setOnClickListener {
            mostrarDialogoPermiso(workerId)
        }

        cargarAsistencias(
            workerId,
            nombreEmpleado,
            rvRegistrosIndividuales,
            tvHorasHoy,
            tvRetardoHoy,
            tvHorasExtraHoy,
            tvSalidaAnticipadaHoy
        )

        return view
    }


    // =====================================================
    // 17 - REPORTE DE ASISTENCIA
    // =====================================================
    private fun cargarAsistencias(
        workerId: Int,
        nombreEmpleado: String,
        recyclerView: RecyclerView,
        tvHorasHoy: TextView,
        tvRetardoHoy: TextView,
        tvHorasExtraHoy: TextView,
        tvSalidaAnticipadaHoy: TextView
    ) {

        lifecycleScope.launch {

            try {

                // =====================================================
                // RANGO: ÚLTIMOS 8 DÍAS
                // =====================================================

                val formatoFecha =
                    SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                    )

                val calendario =
                    Calendar.getInstance()

                // Hoy
                val fechaFin =
                    formatoFecha.format(
                        calendario.time
                    )

                // Hace 7 días + hoy = rango de 8 días
                calendario.add(
                    Calendar.DAY_OF_YEAR,
                    -7
                )

                val fechaInicio =
                    formatoFecha.format(
                        calendario.time
                    )


                // =====================================================
                // SESIÓN
                // =====================================================

                val sharedPreferences =
                    requireContext().getSharedPreferences(
                        "SesionUsuario",
                        android.content.Context.MODE_PRIVATE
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

                    return@launch
                }


                // =====================================================
                // CONSULTAR REPORTE DE ASISTENCIA
                // =====================================================

                val response =
                    RetrofitClient.apiService
                        .obtenerReporteAsistencia(
                            token = "Bearer $token",
                            fechaInicio = fechaInicio,
                            fechaFin = fechaFin,
                            workerId = workerId
                        )


                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    val registrosApi =
                        response.body()!!.data


                    // =================================================
                    // RESUMEN DEL DÍA ACTUAL
                    // =================================================

                    val resumenHoy =
                        registrosApi.firstOrNull {
                            it.fecha == fechaFin
                        }

                    if (resumenHoy != null) {

                        tvHorasHoy.text =
                            String.format(
                                Locale.US,
                                "%.1f h",
                                resumenHoy.horas_totales
                            )

                        tvRetardoHoy.text =
                            "${resumenHoy.minutos_retardo} min"

                        tvHorasExtraHoy.text =
                            String.format(
                                Locale.US,
                                "%.1f h",
                                resumenHoy.horas_extra
                            )

                        tvSalidaAnticipadaHoy.text =
                            "${resumenHoy.minutos_salida_anticipada} min"

                    } else {

                        tvHorasHoy.text = "0.0 h"
                        tvRetardoHoy.text = "0 min"
                        tvHorasExtraHoy.text = "0.0 h"
                        tvSalidaAnticipadaHoy.text = "0 min"
                    }


                    // =================================================
                    // HISTORIAL DE LOS ÚLTIMOS 8 DÍAS
                    // MÁS RECIENTE PRIMERO
                    // =================================================

                    val registrosPantalla =
                        registrosApi
                            .sortedByDescending {
                                it.fecha
                            }
                            .map { registro ->

                                val estado =
                                    if (registro.minutos_retardo > 0) {
                                        "Retardo"
                                    } else {
                                        "Asistencia"
                                    }

                                val horasTexto =
                                    String.format(
                                        Locale.US,
                                        "%.1f h",
                                        registro.horas_totales
                                    )

                                RegistroAsistenciaDummy(
                                    nombreEmpleado,
                                    "${registro.fecha} • $horasTexto",
                                    estado,
                                    if (registro.minutos_retardo > 0) {
                                        "${registro.minutos_retardo} min tarde"
                                    } else {
                                        "A tiempo"
                                    }
                                )
                            }


                    recyclerView.adapter =
                        AsistenciaAdapter(
                            registrosPantalla
                        ) {
                        }


                    if (registrosPantalla.isEmpty()) {

                        Toast.makeText(
                            requireContext(),
                            "No hay registros de asistencia en los últimos 8 días",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {

                    val error =
                        response.errorBody()?.string()

                    Toast.makeText(
                        requireContext(),
                        "Error ${response.code()}: $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    requireContext(),
                    "Error de red: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    // =====================================================
    // 18 - DIÁLOGO PARA REGISTRAR PERMISO
    // =====================================================
    private fun mostrarDialogoPermiso(
        workerId: Int
    ) {

        val contenedor =
            LinearLayout(requireContext()).apply {

                orientation = LinearLayout.VERTICAL

                val padding =
                    (20 * resources.displayMetrics.density)
                        .toInt()

                setPadding(
                    padding,
                    padding / 2,
                    padding,
                    0
                )
            }

        val etFecha =
            EditText(requireContext()).apply {

                hint = "Fecha del permiso"

                val fechaActual =
                    SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                    ).format(Date())

                setText(fechaActual)

                isFocusable = false
                isClickable = true
            }

        val etMotivo =
            EditText(requireContext()).apply {

                hint = "Motivo del permiso"
            }

        contenedor.addView(etFecha)
        contenedor.addView(etMotivo)

        etFecha.setOnClickListener {

            val calendario =
                Calendar.getInstance()

            android.app.DatePickerDialog(
                requireContext(),
                { _, year, month, day ->

                    val fecha =
                        String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                        )

                    etFecha.setText(fecha)
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val dialogo =
            MaterialAlertDialogBuilder(
                requireContext()
            )
                .setTitle("Registrar permiso")
                .setMessage(
                    "Trabajador #$workerId"
                )
                .setView(contenedor)
                .setNegativeButton(
                    "Cancelar",
                    null
                )
                .setPositiveButton(
                    "Registrar",
                    null
                )
                .create()

        dialogo.setOnShowListener {

            dialogo
                .getButton(
                    DialogInterface.BUTTON_POSITIVE
                )
                .setOnClickListener {

                    val fecha =
                        etFecha.text
                            .toString()
                            .trim()

                    val motivo =
                        etMotivo.text
                            .toString()
                            .trim()

                    if (motivo.isEmpty()) {

                        etMotivo.error =
                            "Escribe el motivo"

                        return@setOnClickListener
                    }

                    registrarPermiso(
                        workerId,
                        fecha,
                        motivo,
                        dialogo
                    )
                }
        }

        dialogo.show()
    }

    private fun registrarPermiso(
        workerId: Int,
        fecha: String,
        motivo: String,
        dialogo: AlertDialog
    ) {

        viewLifecycleOwner.lifecycleScope.launch {

            val sharedPreferences =
                requireContext().getSharedPreferences(
                    "SesionUsuario",
                    android.content.Context.MODE_PRIVATE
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

                return@launch
            }

            try {

                val request =
                    PermisoRequest(
                        worker_id = workerId,
                        fecha_permiso = fecha,
                        motivo = motivo
                    )

                val response =
                    RetrofitClient.apiService
                        .registrarPermiso(
                            token = "Bearer $token",
                            request = request
                        )

                if (response.isSuccessful) {

                    Toast.makeText(
                        requireContext(),
                        response.body()?.message
                            ?: "Permiso registrado correctamente",
                        Toast.LENGTH_LONG
                    ).show()

                    dialogo.dismiss()

                } else {

                    val error =
                        response.errorBody()?.string()

                    Toast.makeText(
                        requireContext(),
                        "Error ${response.code()}: $error",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    requireContext(),
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}