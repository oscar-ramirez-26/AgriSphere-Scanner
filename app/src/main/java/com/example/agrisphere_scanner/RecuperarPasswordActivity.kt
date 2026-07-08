package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class RecuperarPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_password)

        val btnEnviarInstrucciones = findViewById<MaterialButton>(R.id.btnEnviarInstrucciones)
        val tvVolverLogin = findViewById<TextView>(R.id.tvVolverLogin)
        val etCorreoRecuperacion = findViewById<TextInputEditText>(R.id.etCorreoRecuperacion)

        // Acción para regresar al Login
        tvVolverLogin.setOnClickListener {
            finish()
        }

        btnEnviarInstrucciones.setOnClickListener {
            val correo = etCorreoRecuperacion.text.toString().trim()

            if (correo.isEmpty()) {
                etCorreoRecuperacion.error = "Por favor, ingresa tu correo"
                return@setOnClickListener
            }

            // Deshabilitar el botón para evitar doble clic mientras carga
            btnEnviarInstrucciones.isEnabled = false
            btnEnviarInstrucciones.text = "ENVIANDO..."

            // Lanzar petición a la API en segundo plano
            lifecycleScope.launch {
                try {
                    val request = SolicitarCodigoRequest(correo = correo)

                    Log.d("API_AGRISPHERE", "Enviando petición con correo: $correo")

                    val response = RetrofitClient.apiService.solicitarCodigoRecuperacion(request)

                    Log.d("API_AGRISPHERE", "Código de respuesta HTTP: ${response.code()}")

                    if (response.isSuccessful) {
                        Log.d("API_AGRISPHERE", "Éxito: ${response.body()}")
                        Toast.makeText(this@RecuperarPasswordActivity, "Código enviado a tu correo", Toast.LENGTH_SHORT).show()

                        // Brincar a la pantalla 2 y mandar el correo
                        val intent = Intent(this@RecuperarPasswordActivity, VerificacionCodigoActivity::class.java)
                        intent.putExtra("EMAIL_USUARIO", correo)
                        startActivity(intent)

                    } else {
                        Log.e("API_AGRISPHERE", "Error del servidor: ${response.errorBody()?.string()}")
                        Toast.makeText(this@RecuperarPasswordActivity, "Error: Correo no encontrado", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("API_AGRISPHERE", "Excepción de red: ${e.message}")
                    Toast.makeText(this@RecuperarPasswordActivity, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                } finally {
                    // Restaurar el botón
                    btnEnviarInstrucciones.isEnabled = true
                    btnEnviarInstrucciones.text = "ENVIAR INSTRUCCIONES"
                }
            }
        }
    }
}