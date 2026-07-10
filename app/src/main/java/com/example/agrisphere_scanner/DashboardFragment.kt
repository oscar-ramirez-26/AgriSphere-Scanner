package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class DashboardFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        // 1. Busca el botón de "Escanear Trabajador"
        val btnEscanearRapido = view.findViewById<Button>(R.id.btnEscanearRapido)

        // 2. Le agrega clic para lanzar la activity del escáner
        btnEscanearRapido.setOnClickListener {
            val intent = Intent(requireContext(), ScannerActivity::class.java)
            startActivity(intent)
        }

        return view
    }
}