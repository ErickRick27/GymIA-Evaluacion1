package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.launch

class IaRutinaActivity : AppCompatActivity() {

    private lateinit var edtPromptIA: EditText
    private lateinit var btnPreguntarIA: Button
    private lateinit var txtRespuestaIA: TextView

    private val modeloIA = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = "gemini-3.5-flash-lite",
        systemInstruction = content {
            text(
                "Eres un entrenador personal certificado. Respondes en español de Chile. " +
                        "Propones rutinas seguras, estructuradas con series, repeticiones y tiempos de descanso, " +
                        "acordes a lo que pida el usuario."
            )
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia_rutina)

        edtPromptIA = findViewById(R.id.edtPromptIA)
        btnPreguntarIA = findViewById(R.id.btnPreguntarIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
    }

    fun preguntarIA(view: View) {
        val consulta = edtPromptIA.text.toString().trim()
        if (consulta.isEmpty()) {
            edtPromptIA.error = getString(R.string.err_campo_vacio)
            edtPromptIA.requestFocus()
            return
        }

        btnPreguntarIA.isEnabled = false
        txtRespuestaIA.text = "Generando rutina con GymIA..."

        lifecycleScope.launch {
            try {
                val respuesta = modeloIA.generateContent(consulta)
                txtRespuestaIA.text = respuesta.text ?: "No se recibió respuesta de la IA."
            } catch (e: Exception) {
                txtRespuestaIA.text = "Error al conectar con la IA: ${e.localizedMessage}"
            } finally {
                btnPreguntarIA.isEnabled = true
            }
        }
    }

    fun volverLista(view: View) {
        finish()
    }
}