package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class VerificacionCodigoActivity : AppCompatActivity() {

    private var correoUsuario: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verificacion_codigo)

        // Recupera el correo que pasó la pantalla anterior
        correoUsuario = intent.getStringExtra("EMAIL_USUARIO") ?: ""

        val btnVerificarCodigo = findViewById<MaterialButton>(R.id.btnVerificarCodigo)
        val tvReenviarCodigo = findViewById<TextView>(R.id.tvReenviarCodigo)

        val casillas = arrayOf(
            findViewById<EditText>(R.id.etDigit1),
            findViewById<EditText>(R.id.etDigit2),
            findViewById<EditText>(R.id.etDigit3),
            findViewById<EditText>(R.id.etDigit4),
            findViewById<EditText>(R.id.etDigit5),
            findViewById<EditText>(R.id.etDigit6)
        )

        configurarAvanceAutomatico(casillas)

        btnVerificarCodigo.setOnClickListener {
            // Junta el texto de las 6 casillas
            val codigoIngresado = casillas.joinToString(separator = "") { it.text.toString() }

            if (codigoIngresado.length < 6) {
                Toast.makeText(this, "Ingresa el código completo de 6 dígitos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnVerificarCodigo.isEnabled = false
            btnVerificarCodigo.text = "VERIFICANDO..."

            // Lanza petición a la API
            lifecycleScope.launch {
                try {
                    val request = VerificarCodigoRequest(correo = correoUsuario, codigo_otp = codigoIngresado)
                    Log.d("API_AGRISPHERE", "Verificando código $codigoIngresado para el correo: $correoUsuario")

                    val response = RetrofitClient.apiService.verificarCodigoOtp(request)

                    if (response.isSuccessful) {
                        // Atrapa el token que viene del servidor
                        val tokenSeguridad = response.body()?.reset_token
                        Log.d("API_AGRISPHERE", "Código Válido. Token recibido: $tokenSeguridad")

                        // Salta a la siguiente pantalla, llevando el correo y código
                        val intent = Intent(this@VerificacionCodigoActivity, NuevaPasswordActivity::class.java)
                        intent.putExtra("EMAIL_USUARIO", correoUsuario)
                        intent.putExtra("RESET_TOKEN", tokenSeguridad) // Mandamos el token real
                        startActivity(intent)

                    } else {
                        Log.e("API_AGRISPHERE", "Código Inválido: ${response.errorBody()?.string()}")
                        Toast.makeText(this@VerificacionCodigoActivity, "Código incorrecto o expirado", Toast.LENGTH_LONG).show()
                        // Limpia las casillas para que intente de nuevo
                        casillas.forEach { it.text.clear() }
                        casillas[0].requestFocus()
                    }
                } catch (e: Exception) {
                    Log.e("API_AGRISPHERE", "Error de red: ${e.message}")
                    Toast.makeText(this@VerificacionCodigoActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                } finally {
                    btnVerificarCodigo.isEnabled = true
                    btnVerificarCodigo.text = "Verificar Código"
                }
            }
        }

        tvReenviarCodigo.setOnClickListener {
            Toast.makeText(this, "Solicitando nuevo código...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarAvanceAutomatico(casillas: Array<EditText>) {
        for (i in casillas.indices) {
            casillas[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < casillas.size - 1) {
                        casillas[i + 1].requestFocus()
                    }
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            casillas[i].setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (casillas[i].text.isEmpty() && i > 0) {
                        casillas[i - 1].requestFocus()
                        casillas[i - 1].text.clear()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
    }
}