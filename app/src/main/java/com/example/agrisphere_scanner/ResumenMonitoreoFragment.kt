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
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ResumenMonitoreoFragment : Fragment() {

    private lateinit var rvListaMonitoreo: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_resumen_monitoreo, container, false)

        rvListaMonitoreo = view.findViewById(R.id.rvListaMonitoreo)
        val fabNuevoReporte = view.findViewById<FloatingActionButton>(R.id.fabNuevoReporte)

        rvListaMonitoreo.layoutManager = LinearLayoutManager(requireContext())

        // Botón para ir al formulario de nuevo reporte
        fabNuevoReporte.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contenedorFragmentos, FormularioMonitoreoFragment())
                .addToBackStack(null)
                .commit()
        }

        // Llamada a la función que descarga los datos
        cargarHistorialDesdeApi()

        return view
    }

    private fun cargarHistorialDesdeApi() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // 1. Lee el token igual que en el formulario
                val sharedPref = requireActivity().getSharedPreferences("SesionUsuario", Context.MODE_PRIVATE)
                val tokenGuardado = sharedPref.getString("TOKEN_JWT", "") ?: ""
                val tokenParaApi = "Bearer $tokenGuardado"

                // 2. Hacer la petición al backend
                val response =
                    RetrofitClient.apiService.obtenerHistorialMonitoreo(
                        token = tokenParaApi
                    )

                // 3. Verificar si fue exitosa
                if (response.isSuccessful && response.body() != null) {

                    val reportesReales = response.body()!!.data

                    // Se pasa al adaptador y refresca la lista
                    rvListaMonitoreo.adapter =
                        MonitoreoAdapter(reportesReales) { reporte ->

                            parentFragmentManager
                                .beginTransaction()
                                .replace(
                                    R.id.contenedorFragmentos,
                                    DetalleMonitoreoFragment.newInstance(
                                        reporte.id_reporte
                                    )
                                )
                                .addToBackStack(null)
                                .commit()
                        }

                } else {
                    Toast.makeText(requireContext(), "Error cargando historial: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Toast.makeText(requireContext(), "Falla de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}