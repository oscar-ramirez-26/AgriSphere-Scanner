package com.example.agrisphere_scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    private var usuarioPendiente: String = ""
    private var passwordPendiente: String = ""


    private val permisosUbicacionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permisos ->

            val ubicacionPrecisa =
                permisos[
                    Manifest.permission.ACCESS_FINE_LOCATION
                ] == true

            if (ubicacionPrecisa) {

                obtenerUbicacionYEntrar()

            } else {

                Toast.makeText(
                    this,
                    "AgriSphere necesita ubicación precisa para validar la geocerca.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }


    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_main
        )

        fusedLocationClient =
            LocationServices
                .getFusedLocationProviderClient(
                    this
                )

        // ==========================================
        // RESTAURAR SESIÓN
        // ==========================================

        if (restaurarSesionSiExiste()) {
            return
        }


        val etEmail =
            findViewById<EditText>(
                R.id.etEmail
            )

        val etPassword =
            findViewById<EditText>(
                R.id.etPassword
            )

        val btnLogin =
            findViewById<Button>(
                R.id.btnLogin
            )

        val tvForgotPassword =
            findViewById<TextView>(
                R.id.tvForgotPassword
            )


        tvForgotPassword.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RecuperarPasswordActivity::class.java
                )
            )
        }


        btnLogin.setOnClickListener {

            usuarioPendiente =
                etEmail.text
                    .toString()
                    .trim()

            passwordPendiente =
                etPassword.text
                    .toString()

            if (
                usuarioPendiente.isBlank() ||
                passwordPendiente.isBlank()
            ) {

                Toast.makeText(
                    this,
                    "Por favor llena todos los campos",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            solicitarUbicacion()
        }
    }


    // ==========================================
    // UBICACIÓN
    // ==========================================

    private fun solicitarUbicacion() {

        val permisoPreciso =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (permisoPreciso) {

            obtenerUbicacionYEntrar()

        } else {

            permisosUbicacionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }


    private fun obtenerUbicacionYEntrar() {

        val permisoPreciso =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (!permisoPreciso) {

            Toast.makeText(
                this,
                "No se otorgó acceso a la ubicación precisa",
                Toast.LENGTH_SHORT
            ).show()

            return
        }


        Toast.makeText(
            this,
            "Obteniendo ubicación...",
            Toast.LENGTH_SHORT
        ).show()


        val cancellationToken =
            CancellationTokenSource()


        fusedLocationClient
            .getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            )
            .addOnSuccessListener { location ->

                if (location == null) {

                    Toast.makeText(
                        this,
                        "No fue posible obtener tu ubicación. Verifica que el GPS esté activado.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@addOnSuccessListener
                }


                realizarLogin(
                    usuario = usuarioPendiente,
                    password = passwordPendiente,
                    latitud = location.latitude,
                    longitud = location.longitude
                )
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    this,
                    "Error al obtener ubicación: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }


    // ==========================================
    // LOGIN
    // ==========================================

    private fun realizarLogin(
        usuario: String,
        password: String,
        latitud: Double,
        longitud: Double
    ) {

        Toast.makeText(
            this,
            "Conectando al servidor...",
            Toast.LENGTH_SHORT
        ).show()


        lifecycleScope.launch(
            Dispatchers.IO
        ) {

            try {

                val peticionLogin =
                    LoginRequest(
                        usuario = usuario,
                        password = password,
                        ui_device = "app_movil",
                        ubicacion = Ubicacion(
                            latitud = latitud,
                            longitud = longitud
                        )
                    )


                val response =
                    RetrofitClient
                        .apiService
                        .iniciarSesion(
                            peticionLogin
                        )


                withContext(
                    Dispatchers.Main
                ) {

                    if (response.isSuccessful) {

                        val datosSesion =
                            response.body()?.data

                        val token =
                            datosSesion?.access_token

                        val usuarioId =
                            datosSesion?.usuario_id

                        val rol =
                            datosSesion?.rol


                        if (
                            token != null &&
                            usuarioId != null &&
                            !rol.isNullOrBlank()
                        ) {

                            val rolNormalizado =
                                normalizarRol(
                                    rol
                                )


                            getSharedPreferences(
                                "SesionUsuario",
                                MODE_PRIVATE
                            )
                                .edit()
                                .putString(
                                    "TOKEN_JWT",
                                    token
                                )
                                .putInt(
                                    "ID_USUARIO",
                                    usuarioId
                                )
                                .putString(
                                    "ROL_USUARIO",
                                    rolNormalizado
                                )
                                .apply()


                            Toast.makeText(
                                this@MainActivity,
                                "Sesión iniciada · $rolNormalizado",
                                Toast.LENGTH_SHORT
                            ).show()


                            abrirDashboard()

                        } else {

                            Toast.makeText(
                                this@MainActivity,
                                "El servidor devolvió una sesión incompleta",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    } else {

                        val error =
                            response
                                .errorBody()
                                ?.string()

                        Toast.makeText(
                            this@MainActivity,
                            "Error: $error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }


            } catch (e: Exception) {

                withContext(
                    Dispatchers.Main
                ) {

                    Toast.makeText(
                        this@MainActivity,
                        "Error de red: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }


    // ==========================================
    // SESIÓN PERSISTENTE
    // ==========================================

    private fun restaurarSesionSiExiste():
            Boolean {

        val preferences =
            getSharedPreferences(
                "SesionUsuario",
                MODE_PRIVATE
            )

        val token =
            preferences.getString(
                "TOKEN_JWT",
                null
            )

        val usuarioId =
            preferences.getInt(
                "ID_USUARIO",
                -1
            )

        val rol =
            preferences.getString(
                "ROL_USUARIO",
                null
            )


        if (
            !token.isNullOrBlank() &&
            usuarioId > 0 &&
            !rol.isNullOrBlank() &&
            tokenSigueVigente(token)
        ) {

            abrirDashboard()

            return true
        }


        if (!token.isNullOrBlank()) {

            preferences
                .edit()
                .clear()
                .apply()
        }


        return false
    }


    private fun tokenSigueVigente(
        token: String
    ): Boolean {

        return try {

            val partes =
                token.split(".")

            if (partes.size != 3) {
                return false
            }


            val payloadBytes =
                Base64.decode(
                    partes[1],
                    Base64.URL_SAFE or
                            Base64.NO_PADDING or
                            Base64.NO_WRAP
                )


            val payload =
                JSONObject(
                    String(
                        payloadBytes,
                        Charsets.UTF_8
                    )
                )


            val expiracion =
                payload.optLong(
                    "exp",
                    0L
                )


            val ahora =
                System.currentTimeMillis() /
                        1000L


            expiracion > ahora

        } catch (e: Exception) {

            false
        }
    }


    private fun abrirDashboard() {

        val intent =
            Intent(
                this,
                DashboardEncargadoActivity::class.java
            )

        startActivity(intent)

        finish()
    }


    // ==========================================
    // NORMALIZACIÓN DE ROLES
    // ==========================================

    private fun normalizarRol(
        rol: String
    ): String {

        val sinAcentos =
            Normalizer.normalize(
                rol,
                Normalizer.Form.NFD
            )
                .replace(
                    "\\p{Mn}+".toRegex(),
                    ""
                )


        return sinAcentos
            .trim()
            .uppercase(
                Locale.ROOT
            )
            .replace(
                " ",
                "_"
            )
    }
}