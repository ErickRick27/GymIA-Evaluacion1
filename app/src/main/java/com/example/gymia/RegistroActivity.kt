package com.example.gymia

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var edtNombreUsuario: EditText
    private lateinit var edtCorreoRegistro: EditText
    private lateinit var edtContrasenaRegistro: EditText
    private lateinit var edtRepetirContrasena: EditText
    private lateinit var rgObjetivo: RadioGroup
    private lateinit var chkTerminos: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()
        edtNombreUsuario = findViewById(R.id.edtNombreUsuario)
        edtCorreoRegistro = findViewById(R.id.edtCorreoRegistro)
        edtContrasenaRegistro = findViewById(R.id.edtContrasenaRegistro)
        edtRepetirContrasena = findViewById(R.id.edtRepetirContrasena)
        rgObjetivo = findViewById(R.id.rgObjetivo)
        chkTerminos = findViewById(R.id.chkTerminos)
    }

    fun registrar(view: View) {
        val nombre = edtNombreUsuario.text.toString().trim()
        val correo = edtCorreoRegistro.text.toString().trim()
        val clave = edtContrasenaRegistro.text.toString()
        val repetirClave = edtRepetirContrasena.text.toString()

        if (nombre.isEmpty()) {
            edtNombreUsuario.error = getString(R.string.err_nombre_vacio)
            edtNombreUsuario.requestFocus()
            return
        }
        if (correo.isEmpty()) {
            edtCorreoRegistro.error = getString(R.string.err_correo_vacio)
            edtCorreoRegistro.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreoRegistro.error = getString(R.string.err_correo_invalido)
            edtCorreoRegistro.requestFocus()
            return
        }
        if (clave.length < 6) {
            edtContrasenaRegistro.error = getString(R.string.err_clave_corta)
            edtContrasenaRegistro.requestFocus()
            return
        }
        if (clave != repetirClave) {
            edtRepetirContrasena.error = getString(R.string.err_claves_distintas)
            edtRepetirContrasena.requestFocus()
            return
        }
        if (!chkTerminos.isChecked) {
            Toast.makeText(this, getString(R.string.toast_terminos), Toast.LENGTH_SHORT).show()
            return
        }

        val idSeleccionado = rgObjetivo.checkedRadioButtonId
        val objetivo = if (idSeleccionado != -1) {
            findViewById<RadioButton>(idSeleccionado).text.toString()
        } else {
            getString(R.string.opcion_hipertrofia)
        }

        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    auth.signOut()
                    val mensaje = getString(R.string.toast_registro_ok, nombre, objetivo)
                    Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    if (task.exception is FirebaseAuthUserCollisionException) {
                        edtCorreoRegistro.error = getString(R.string.err_correo_existente)
                        edtCorreoRegistro.requestFocus()
                    } else {
                        val errorMsg = task.exception?.localizedMessage ?: getString(R.string.err_correo_invalido)
                        edtCorreoRegistro.error = errorMsg
                        edtCorreoRegistro.requestFocus()
                    }
                }
            }
    }

    fun volverALogin(view: View) {
        finish()
    }
}
