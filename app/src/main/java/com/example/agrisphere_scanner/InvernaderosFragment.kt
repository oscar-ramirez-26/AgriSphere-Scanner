package com.example.agrisphere_scanner

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class InvernaderosFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view =
            inflater.inflate(
                R.layout.fragment_invernaderos,
                container,
                false
            )

        val rvInvernaderos =
            view.findViewById<RecyclerView>(
                R.id.rvInvernaderos
            )

        rvInvernaderos.layoutManager =
            LinearLayoutManager(
                requireContext()
            )

        val preferences =
            requireContext()
                .getSharedPreferences(
                    "SesionUsuario",
                    Context.MODE_PRIVATE
                )

        val token =
            preferences.getString(
                "TOKEN_JWT",
                null
            )

        if (token.isNullOrBlank()) {

            Toast.makeText(
                requireContext(),
                "No se encontró una sesión válida",
                Toast.LENGTH_SHORT
            ).show()

            return view
        }

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                val response =
                    RetrofitClient.apiService
                        .obtenerDashboard(
                            "Bearer $token"
                        )

                if (
                    response.isSuccessful &&
                    response.body() != null
                ) {

                    val invernaderos =
                        response.body()!!
                            .invernaderos

                    rvInvernaderos.adapter =
                        InvernaderoAdapter(
                            invernaderos
                        )

                    if (invernaderos.isEmpty()) {

                        Toast.makeText(
                            requireContext(),
                            "No hay invernaderos disponibles",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {

                    Toast.makeText(
                        requireContext(),
                        "No fue posible cargar los invernaderos",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                if (e is CancellationException) throw e

                Toast.makeText(
                    requireContext(),
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        return view
    }
}
