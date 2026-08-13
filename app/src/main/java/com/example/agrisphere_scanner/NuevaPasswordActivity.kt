package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class NuevaPasswordActivity : AppCompatActivity() {

    private var correoUsuario: String = ""
    private var resetToken: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_password)

        // 1. Recupera el correo y el token JWT de la pantalla anterior
        correoUsuario = intent.getStringExtra("EMAIL_USUARIO") ?: ""
        resetToken = intent.getStringExtra("RESET_TOKEN") ?: ""

        val etNuevaPassword = findViewById<TextInputEditText>(R.id.etNuevaPassword)
        val etConfirmarPassword = findViewById<TextInputEditText>(R.id.etConfirmarPassword)
        val btnGuardarPassword = findViewById<MaterialButton>(R.id.btnCambiarPassword)

        btnGuardarPassword.setOnClickListener {
            val pass1 = etNuevaPassword.text.toString()
            val pass2 = etConfirmarPassword.text.toString()

            // 2. Validaciones locales
            if (pass1.isEmpty() || pass2.isEmpty()) {
                Toast.makeText(this, "Por favor, llena ambos campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass1 != pass2) {
                etConfirmarPassword.error = "Las contraseñas no coinciden"
                return@setOnClickListener
            }

            if (pass1.length < 8) {
                Toast.makeText(
                    this,
                    "La contraseña debe tener al menos 8 caracteres",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!pass1.any { it.isUpperCase() }) {
                Toast.makeText(
                    this,
                    "Debe contener al menos una letra mayúscula",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!pass1.any { it.isLowerCase() }) {
                Toast.makeText(
                    this,
                    "Debe contener al menos una letra minúscula",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!pass1.any { it.isDigit() }) {
                Toast.makeText(
                    this,
                    "Debe contener al menos un número",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (!pass1.any { !it.isLetterOrDigit() }) {
                Toast.makeText(
                    this,
                    "Debe contener al menos un símbolo",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnGuardarPassword.isEnabled = false
            btnGuardarPassword.text = "GUARDANDO..."

            // 3. Petición a FastAPI
            lifecycleScope.launch {
                try {
                    val request = ResetPasswordRequest(
                        reset_token = resetToken,
                        nueva_password = pass1
                    )

                    Log.d("API_AGRISPHERE", "Enviando nueva contraseña para: $correoUsuario")

                    val response = RetrofitClient.apiService.cambiarPasswordFinal(request)

                    if (response.isSuccessful) {
                        Log.d("API_AGRISPHERE", "Contraseña cambiada con éxito")

                        // 4. Salta a la pantalla de éxito
                        val intent = Intent(this@NuevaPasswordActivity, ExitoPasswordActivity::class.java)

                        // Limpia la pila de pantallas para que no pueda regresar con el botón "Atrás"
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)

                    } else {
                        val errorMsg = response.errorBody()?.string()
                        Log.e("API_AGRISPHERE", "Error 422 detallado: $errorMsg")
                        Toast.makeText(this@NuevaPasswordActivity, "Error: Datos incorrectos ($errorMsg)", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("API_AGRISPHERE", "Excepción de red: ${e.message}")
                    Toast.makeText(this@NuevaPasswordActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                } finally {
                    btnGuardarPassword.isEnabled = true
                    btnGuardarPassword.text = "GUARDAR CONTRASEÑA"
                }
            }
        }
    }
}