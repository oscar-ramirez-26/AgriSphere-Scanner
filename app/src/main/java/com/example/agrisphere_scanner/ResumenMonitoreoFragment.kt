package com.example.agrisphere_scanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ResumenMonitoreoFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_resumen_monitoreo, container, false)

        val rvListaMonitoreo = view.findViewById<RecyclerView>(R.id.rvListaMonitoreo)

        val fabNuevoReporte = view.findViewById<FloatingActionButton>(R.id.fabNuevoReporte)

        val listaReportes = listOf(
            RegistroMonitoreoDummy(
                "Crítico", "Plaga", "Zona Sur, Sección 4",
                "Detección de Araña Roja en cultivos de tomate. Dispersión rápida.", "09:45 AM"
            ),
            RegistroMonitoreoDummy(
                "Alerta", "Enfermedad", "Zona Este, Pasillo Central",
                "Signos leves de oídio en hojas bajas. Requiere aplicación preventiva.", "11:20 AM"
            ),
            RegistroMonitoreoDummy(
                "Estable", "Benéficos", "Zona Norte, Bloque A",
                "Población de mariquitas estable controlando pulgones naturales.", "02:15 PM"
            )
        )

        rvListaMonitoreo.layoutManager = LinearLayoutManager(requireContext())
        rvListaMonitoreo.adapter = MonitoreoAdapter(listaReportes)

        fabNuevoReporte.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contenedorFragmentos, FormularioMonitoreoFragment())
                .addToBackStack(null) // Para poder regresar con el botón "Atrás"
                .commit()
        }

        return view
    }
}