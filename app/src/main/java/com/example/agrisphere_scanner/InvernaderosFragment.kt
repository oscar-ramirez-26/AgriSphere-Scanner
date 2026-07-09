package com.example.agrisphere_scanner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InvernaderosFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Diseño base
        val view = inflater.inflate(R.layout.fragment_invernaderos, container, false)

        val rvInvernaderos = view.findViewById<RecyclerView>(R.id.rvInvernaderos)

        // Datos estáticos
        val listaInvernaderos = listOf(
            InvernaderoDummy(
                nombre = "Invernadero 01",
                trabajadores = listOf(
                    TrabajadorDummy("Carlos M.", "Zona 1", "3 Plagas detectadas", "Foco: Sección Norte", "Alta (98%)"),
                    TrabajadorDummy("Ana P.", "Zona 2", "Sin enfermedades", "Revisión completa", "Alta (99%)")
                )
            ),
            InvernaderoDummy(
                nombre = "Invernadero 02",
                trabajadores = listOf(
                    TrabajadorDummy("Juan P.", "Zona 1", "Sin novedades", "Todo en orden", "Alta (95%)"),
                    TrabajadorDummy("Rosa M.", "Zona 2", "Sin novedades", "Todo en orden", "Media (92%)")
                )
            )
        )

        // Pasa datos a la lista vertical
        rvInvernaderos.layoutManager = LinearLayoutManager(requireContext())
        rvInvernaderos.adapter = InvernaderoAdapter(listaInvernaderos)

        return view
    }
}