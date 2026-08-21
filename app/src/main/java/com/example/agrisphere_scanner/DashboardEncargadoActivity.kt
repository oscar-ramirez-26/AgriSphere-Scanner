package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.core.content.edit
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class DashboardEncargadoActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var rolUsuario: String
    private var ultimoCambioPantalla = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_encargado)
        val contenedorFragmentos = findViewById<View>(R.id.contenedorFragmentos)

        ViewCompat.setOnApplyWindowInsetsListener(contenedorFragmentos) { view, insets ->

            val zonasSeguras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.updatePadding(
                top = zonasSeguras.top
            )

            insets
        }

        ViewCompat.requestApplyInsets(contenedorFragmentos)

        bottomNav =
            findViewById(
                R.id.bottomNavigationView
            )

        // Recuperar el rol guardado durante el login
        val sharedPreferences =
            getSharedPreferences(
                "SesionUsuario",
                MODE_PRIVATE
            )

        rolUsuario =
            sharedPreferences.getString(
                "ROL_USUARIO",
                ""
            ) ?: ""

        // Si por alguna razón no existe un rol válido,
        // no dejamos entrar a la aplicación.
        if (
            rolUsuario != "USUARIO" &&
            rolUsuario != "OFICINA" &&
            rolUsuario != "JEFE_AREA"
        ) {

            sharedPreferences.edit()
                .clear()
                .apply()

            Toast.makeText(
                this,
                "La sesión no contiene un rol válido",
                Toast.LENGTH_LONG
            ).show()

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )

            finish()
            return
        }

        configurarMenuPorRol()

        // Pantalla inicial
        if (savedInstanceState == null) {

            abrirInicio()
        }

        bottomNav.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_inicio -> {

                    abrirInicio()
                }

                R.id.nav_mi_qr -> {

                    if (rolUsuario == "USUARIO") {

                        replaceFragment(
                            MiQrFragment()
                        )

                    } else {

                        false
                    }
                }

                R.id.nav_invernaderos -> {

                    if (esEncargado()) {

                        replaceFragment(
                            InvernaderosFragment()
                        )

                    } else {

                        false
                    }
                }

                R.id.nav_historial -> {

                    if (esEncargado()) {

                        replaceFragment(
                            HistorialFragment()
                        )

                    } else {

                        false
                    }
                }

                R.id.nav_monitoreo -> {

                    replaceFragment(
                        ResumenMonitoreoFragment()
                    )
                }

                else -> false
            }
        }
    }


    private fun configurarMenuPorRol() {

        val menu =
            bottomNav.menu

        when (rolUsuario) {

            "USUARIO" -> {

                menu.findItem(
                    R.id.nav_mi_qr
                ).isVisible = true

                menu.findItem(
                    R.id.nav_invernaderos
                ).isVisible = false

                menu.findItem(
                    R.id.nav_historial
                ).isVisible = false
            }

            "OFICINA",
            "JEFE_AREA" -> {

                menu.findItem(
                    R.id.nav_mi_qr
                ).isVisible = false

                menu.findItem(
                    R.id.nav_invernaderos
                ).isVisible = true

                menu.findItem(
                    R.id.nav_historial
                ).isVisible = true
            }
        }
    }


    private fun esEncargado(): Boolean {

        return rolUsuario == "OFICINA" ||
                rolUsuario == "JEFE_AREA"
    }


    private fun replaceFragment(
        fragment: Fragment
    ): Boolean {

        val ahora = SystemClock.elapsedRealtime()

        // Evita varios cambios de pantalla en el mismo instante.
        if (ahora - ultimoCambioPantalla < 300L) {
            return false
        }

        if (supportFragmentManager.isStateSaved) {
            return false
        }

        val fragmentActual =
            supportFragmentManager.findFragmentById(
                R.id.contenedorFragmentos
            )

        if (fragmentActual?.javaClass == fragment.javaClass) {
            return true
        }

        ultimoCambioPantalla = ahora

        supportFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .replace(
                R.id.contenedorFragmentos,
                fragment
            )
            .commit()

        return true
    }
    private fun abrirInicio(): Boolean {

        return if (rolUsuario == "USUARIO") {

            replaceFragment(
                DashboardTrabajadorFragment()
            )

        } else {

            replaceFragment(
                DashboardFragment()
            )
        }
    }

    fun cerrarSesion() {
        getSharedPreferences(
            "SesionUsuario",
            MODE_PRIVATE
        )
            .edit {
                clear()
            }

        val intent =
            Intent(
                this,
                MainActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

        startActivity(intent)
        finish()
    }
}