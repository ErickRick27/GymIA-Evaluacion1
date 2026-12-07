package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class IaRutinaActivity : AppCompatActivity() {

    private lateinit var edtPromptIA: EditText
    private lateinit var txtRespuestaIA: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia_rutina)

        edtPromptIA = findViewById(R.id.edtPromptIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
    }

    fun preguntarIA(view: View) {
        val consulta = edtPromptIA.text.toString().trim()
        if (consulta.isEmpty()) {
            edtPromptIA.error = getString(R.string.err_campo_vacio)
            edtPromptIA.requestFocus()
            return
        }

        txtRespuestaIA.text = getString(R.string.ejemplo_respuesta_ia)
    }

    fun volverLista(view: View) {
        finish()
    }
}
