package com.example.gymia

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var edtCorreo: EditText
    private lateinit var edtContrasena: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            startActivity(Intent(this, ListaRutinasActivity::class.java))
            finish()
            return
        }

        edtCorreo = findViewById(R.id.edtCorreo)
        edtContrasena = findViewById(R.id.edtContrasena)
    }

    fun ingresar(view: View) {
        val correo = edtCorreo.text.toString().trim()
        val clave = edtContrasena.text.toString()

        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.err_correo_vacio)
            edtCorreo.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.err_correo_invalido)
            edtCorreo.requestFocus()
            return
        }
        if (clave.length < 6) {
            edtContrasena.error = getString(R.string.err_clave_corta)
            edtContrasena.requestFocus()
            return
        }

        auth.signInWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.toast_login_ok), Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, ListaRutinasActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, getString(R.string.toast_login_error), Toast.LENGTH_SHORT).show()
                }
            }
    }

    fun irARegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }
}
