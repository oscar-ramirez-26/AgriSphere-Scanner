package com.example.agrisphere_scanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class DashboardEncargadoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_encargado)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        // 1. cargar el dashboard por defecto
        if (savedInstanceState == null) {
            replaceFragment(DashboardFragment())
        }

        // 2. escuchar los clics en la barra inferior
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    replaceFragment(DashboardFragment())
                    true
                }
                R.id.nav_invernaderos -> {
                    replaceFragment(InvernaderosFragment())
                    true
                }
                R.id.nav_historial -> {
                    replaceFragment(HistorialFragment())
                    //replaceFragment(AsistenciaIndividualFragment())
                    true
                }
                R.id.nav_monitoreo -> {
                    replaceFragment(ResumenMonitoreoFragment())
                    true
                }
                else -> false
            }
        }
    }

    // 3. función para el intercambio de los fragments
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorFragmentos, fragment)
            .commit()
    }
}