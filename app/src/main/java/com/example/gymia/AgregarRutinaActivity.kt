package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AgregarRutinaActivity : AppCompatActivity() {

    private lateinit var edtNombreEjercicio: EditText
    private lateinit var edtPesoEjercicio: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_rutina)

        edtNombreEjercicio = findViewById(R.id.edtNombreEjercicio)
        edtPesoEjercicio = findViewById(R.id.edtPesoEjercicio)
    }

    fun guardarEjercicio(view: View) {
        val nombre = edtNombreEjercicio.text.toString().trim()
        val peso = edtPesoEjercicio.text.toString().trim()

        if (nombre.isEmpty()) {
            edtNombreEjercicio.error = getString(R.string.err_campo_vacio)
            edtNombreEjercicio.requestFocus()
            return
        }
        if (peso.isEmpty()) {
            edtPesoEjercicio.error = getString(R.string.err_campo_vacio)
            edtPesoEjercicio.requestFocus()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val datos = hashMapOf(
            "nombre" to nombre,
            "peso" to peso,
            "series" to 0,
            "repeticiones" to 0,
            "historialSeries" to emptyList<Int>()
        )

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid)
            .collection("ejercicios")
            .add(datos)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.toast_ejercicio_guardado), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        task.exception?.localizedMessage ?: getString(R.string.err_firestore),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    fun volverLista(view: View) {
        finish()
    }
}