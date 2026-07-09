package com.example.agrisphere_scanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistorialFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflar el diseño
        val view = inflater.inflate(R.layout.fragment_historial, container, false)

        val rvListaAsistencias = view.findViewById<RecyclerView>(R.id.rvListaAsistencias)

        // Datos de prueba
        val listaRegistros = listOf(
            RegistroAsistenciaDummy("Carlos Mendoza", "Invernadero A-01", "Asistencia", "07:55 AM"),
            RegistroAsistenciaDummy("Lucia Rojas", "Invernadero B-04", "Retardo", "08:15 AM"),
            RegistroAsistenciaDummy("Miguel Ángel Ruiz", "Invernadero C-02", "Falta", "20/07/2026"),
            RegistroAsistenciaDummy("Roberto Garza", "Invernadero A-01", "Asistencia", "07:58 AM")
        )

        // Mostrar la lista vertical
        rvListaAsistencias.layoutManager = LinearLayoutManager(requireContext())
        // Pasamos la lista y abrimos las llaves para definir qué pasa al hacer clic
        rvListaAsistencias.adapter = AsistenciaAdapter(listaRegistros) {

            // Navegamos al fragmento individual
            parentFragmentManager.beginTransaction()
                .replace(R.id.contenedorFragmentos, AsistenciaIndividualFragment()) // ¡ATENCIÓN A ESTA LÍNEA!
                .addToBackStack(null) // Esto permite regresar con el botón de "Atrás" del celular
                .commit()
        }

        return view
    }
}