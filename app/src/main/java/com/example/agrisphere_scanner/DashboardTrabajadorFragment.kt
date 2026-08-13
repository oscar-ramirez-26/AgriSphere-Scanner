package com.example.agrisphere_scanner

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardTrabajadorFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_dashboard_trabajador,
                container,
                false
            )

        val tvNombre =
            view.findViewById<TextView>(
                R.id.tvNombreTrabajador
            )

        val tvRol =
            view.findViewById<TextView>(
                R.id.tvRolTrabajador
            )

        val tvDepartamento =
            view.findViewById<TextView>(
                R.id.tvDepartamentoTrabajador
            )

        val btnMonitoreo =
            view.findViewById<Button>(
                R.id.btnIrMonitoreoTrabajador
            )
        val btnCerrarSesion =
            view.findViewById<Button>(
                R.id.btnCerrarSesionTrabajador
            )

        btnCerrarSesion.setOnClickListener {

            (activity as? DashboardEncargadoActivity)
                ?.cerrarSesion()
        }

        btnMonitoreo.setOnClickListener {

            parentFragmentManager
                .beginTransaction()
                .replace(
                    R.id.contenedorFragmentos,
                    ResumenMonitoreoFragment()
                )
                .commit()
        }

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

        if (token == null) {

            Toast.makeText(
                requireContext(),
                "No se encontró la sesión",
                Toast.LENGTH_SHORT
            ).show()

            return view
        }

        cargarPerfil(
            token,
            tvNombre,
            tvRol,
            tvDepartamento
        )

        return view
    }


    private fun cargarPerfil(
        token: String,
        tvNombre: TextView,
        tvRol: TextView,
        tvDepartamento: TextView
    ) {

        viewLifecycleOwner
            .lifecycleScope
            .launch(Dispatchers.IO) {

                try {

                    val response =
                        RetrofitClient
                            .apiService
                            .obtenerPerfilEmpleado(
                                "Bearer $token"
                            )

                    withContext(
                        Dispatchers.Main
                    ) {

                        if (
                            response.isSuccessful &&
                            response.body() != null
                        ) {

                            val perfil =
                                response.body()!!.data

                            tvNombre.text =
                                perfil.nombre_completo

                            tvRol.text =
                                "Rol: ${perfil.rol}"

                            tvDepartamento.text =
                                if (
                                    perfil.departamento
                                        .isNullOrBlank()
                                ) {
                                    "Área no asignada"
                                } else {
                                    "Área: ${perfil.departamento}"
                                }

                        } else {

                            val error =
                                response
                                    .errorBody()
                                    ?.string()

                            Toast.makeText(
                                requireContext(),
                                "Error Perfil ${response.code()}: $error",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                } catch (e: Exception) {

                    withContext(
                        Dispatchers.Main
                    ) {

                        Toast.makeText(
                            requireContext(),
                            "Error de red: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
    }
}