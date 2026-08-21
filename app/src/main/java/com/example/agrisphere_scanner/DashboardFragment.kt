package com.example.agrisphere_scanner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_dashboard,
            container,
            false
        )

        val btnEscanearRapido =
            view.findViewById<Button>(R.id.btnEscanearRapido)

        val btnCerrarSesion =
            view.findViewById<Button>(
                R.id.btnCerrarSesion
            )

        val tvPerfilUsuario =
            view.findViewById<TextView>(R.id.tvPerfilUsuario)

        val tvPlagas =
            view.findViewById<TextView>(R.id.tvPlagas)

        val tvBeneficos =
            view.findViewById<TextView>(R.id.tvBeneficos)

        val tvEnfermedades =
            view.findViewById<TextView>(R.id.tvEnfermedades)

        val tvPersonal =
            view.findViewById<TextView>(
                R.id.tvPersonal
            )

        btnEscanearRapido.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ScannerActivity::class.java
            )
            startActivity(intent)
        }

        btnCerrarSesion.setOnClickListener {

            (activity as? DashboardEncargadoActivity)
                ?.cerrarSesion()
        }

        // Recuperar JWT guardado durante el login
        val sharedPreferences =
            requireContext().getSharedPreferences(
                "SesionUsuario",
                Context.MODE_PRIVATE
            )

        val token =
            sharedPreferences.getString(
                "TOKEN_JWT",
                null
            )

        if (token == null) {

            tvPerfilUsuario.text = "Sesión no disponible"

            Toast.makeText(
                requireContext(),
                "No se encontró el token de sesión",
                Toast.LENGTH_SHORT
            ).show()

            return view
        }

        viewLifecycleOwner.lifecycleScope.launch(
            Dispatchers.IO
        ) {

            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerEmpleados(
                            "Bearer $token"
                        )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        tvPersonal.text =
                            response.body()
                                ?.data
                                ?.size
                                ?.toString()
                                ?: "0"

                    } else {

                        tvPersonal.text = "--"
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                withContext(Dispatchers.Main) {
                    tvPersonal.text = "--"
                }
            }
        }

        // =====================================================
        // ENDPOINT 02 - PERFIL DEL EMPLEADO
        // =====================================================

        viewLifecycleOwner.lifecycleScope.launch(
            Dispatchers.IO
        ) {

            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerPerfilEmpleado(
                            "Bearer $token"
                        )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        val perfil =
                            response.body()?.data

                        if (perfil != null) {

                            tvPerfilUsuario.text =
                                "${perfil.nombre_completo} · ${perfil.rol}"

                        } else {

                            tvPerfilUsuario.text =
                                "Perfil no disponible"
                        }

                    } else {

                        val error =
                            response.errorBody()?.string()

                        tvPerfilUsuario.text =
                            "No fue posible cargar el perfil"

                        Toast.makeText(
                            requireContext(),
                            "Error Perfil ${response.code()}: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                withContext(Dispatchers.Main) {

                    tvPerfilUsuario.text =
                        "Sin conexión con el servidor"

                    Toast.makeText(
                        requireContext(),
                        "Error Perfil: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // =====================================================
        // ENDPOINT 11 - RESUMEN DEL DASHBOARD
        // =====================================================

        viewLifecycleOwner.lifecycleScope.launch(
            Dispatchers.IO
        ) {

            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerDashboard(
                            "Bearer $token"
                        )

                withContext(Dispatchers.Main) {

                    if (response.isSuccessful) {

                        val dashboard =
                            response.body()

                        if (dashboard != null) {

                            tvPlagas.text =
                                dashboard.plagas_detectadas.toString()

                            tvBeneficos.text =
                                dashboard.insectos_beneficos.toString()

                            tvEnfermedades.text =
                                dashboard.focos_enfermedad.toString()
                        }

                    } else {

                        val error =
                            response.errorBody()?.string()

                        Toast.makeText(
                            requireContext(),
                            "Error Dashboard ${response.code()}: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        requireContext(),
                        "Error Dashboard: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        return view
    }
}