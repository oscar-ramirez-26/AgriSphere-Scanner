package com.example.agrisphere_scanner

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class ExitoPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exito_password)

        val btnIrAlLogin = findViewById<MaterialButton>(R.id.btnIrAlLogin)

        btnIrAlLogin.setOnClickListener {
            // Mandamos al usuario a la pantalla de Login, limpiando el historial anterior
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}