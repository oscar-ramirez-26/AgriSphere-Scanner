package com.example.agrisphere_scanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AsistenciaIndividualFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_asistencia_individual, container, false)

        val rvRegistrosIndividuales = view.findViewById<RecyclerView>(R.id.rvRegistrosIndividuales)

        val historialTrabajador = listOf(
            RegistroAsistenciaDummy("Nombre del empleado", "08 May, 2026 • 9h 07m", "Asistencia", "07:55 AM"),
            RegistroAsistenciaDummy("Nombre del empleado", "07 May, 2026 • 9h 13m", "Asistencia", "08:02 AM"),
            RegistroAsistenciaDummy("Nombre del empleado", "06 May, 2026 • 8h 45m", "Retardo", "08:35 AM"),
            RegistroAsistenciaDummy("Nombre del empleado", "05 May, 2026 • 0h 00m", "Falta", "--:--")
        )

        // Configura la lista con el mismo adaptador de la vista general
        rvRegistrosIndividuales.layoutManager = LinearLayoutManager(requireContext())
        rvRegistrosIndividuales.adapter = AsistenciaAdapter(historialTrabajador) {}

        return view
    }
}