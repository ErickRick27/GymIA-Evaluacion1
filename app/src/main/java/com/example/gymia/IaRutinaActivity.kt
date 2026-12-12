package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IaRutinaActivity : AppCompatActivity() {

    private lateinit var edtPromptIA: EditText
    private lateinit var btnPreguntarIA: Button
    private lateinit var txtRespuestaIA: TextView
    private lateinit var btnGuardarRutinaIA: Button

    private val ejerciciosSugeridos = mutableListOf<Pair<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia_rutina)

        edtPromptIA = findViewById(R.id.edtPromptIA)
        btnPreguntarIA = findViewById(R.id.btnPreguntarIA)
        txtRespuestaIA = findViewById(R.id.txtRespuestaIA)
        btnGuardarRutinaIA = findViewById(R.id.btnGuardarRutinaIA)
    }

    fun preguntarIA(view: View) {
        val consulta = edtPromptIA.text.toString().trim()
        if (consulta.isEmpty()) {
            edtPromptIA.error = getString(R.string.err_campo_vacio)
            edtPromptIA.requestFocus()
            return
        }

        btnPreguntarIA.isEnabled = false
        btnGuardarRutinaIA.visibility = View.GONE
        ejerciciosSugeridos.clear()
        txtRespuestaIA.text = getString(R.string.ia_pensando)
        leerEjerciciosYConsultar(consulta)
    }

    private fun leerEjerciciosYConsultar(consulta: String) {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid)
            .collection("ejercicios")
            .get()
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    txtRespuestaIA.text = getString(R.string.ia_error)
                    btnPreguntarIA.isEnabled = true
                    return@addOnCompleteListener
                }

                val docs = task.result
                val listaTexto = if (docs == null || docs.isEmpty) {
                    "Ninguno todavía (el usuario recién empieza y no tiene ejercicios guardados)."
                } else {
                    docs.joinToString("\n") { doc ->
                        val nombre = doc.getString("nombre") ?: ""
                        val peso = doc.getString("peso") ?: ""
                        val series = doc.getLong("series") ?: 0L
                        val reps = doc.getLong("repeticiones") ?: 0L
                        "- $nombre ($peso, $series series x $reps repeticiones)"
                    }
                }

                consultarGemini(consulta, listaTexto)
            }
    }

    private fun consultarGemini(consulta: String, listaTexto: String) {
        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(modelName = getString(R.string.gemini_model))

        val promptFinal = getString(R.string.gemini_prompt_rutina, consulta, listaTexto)

        lifecycleScope.launch {
            try {
                val respuesta = modelo.generateContent(promptFinal)
                val texto = respuesta.text ?: getString(R.string.ia_error)
                txtRespuestaIA.text = texto

                extraerEjercicios(texto)
                if (ejerciciosSugeridos.isNotEmpty()) {
                    btnGuardarRutinaIA.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                txtRespuestaIA.text = getString(R.string.ia_error)
            } finally {
                btnPreguntarIA.isEnabled = true
            }
        }
    }

    private fun extraerEjercicios(texto: String) {
        ejerciciosSugeridos.clear()
        for (linea in texto.lines()) {
            val indice = linea.indexOf("EJERCICIO:", ignoreCase = true)
            if (indice != -1) {
                val contenido = linea.substring(indice)
                val partes = contenido.split("|")
                val nombre = partes[0].substringAfter(":").trim()
                val peso = if (partes.size > 1 && partes[1].contains(":")) {
                    partes[1].substringAfter(":").trim()
                } else {
                    "Peso sugerido"
                }
                if (nombre.isNotEmpty()) {
                    ejerciciosSugeridos.add(Pair(nombre, peso))
                }
            }
        }
    }

    fun guardarRutinaEnEjercicios(view: View) {
        if (ejerciciosSugeridos.isEmpty()) return

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        val coleccion = db.collection("usuarios").document(uid).collection("ejercicios")

        for ((nombre, peso) in ejerciciosSugeridos) {
            val docRef = coleccion.document()
            val datos = hashMapOf(
                "nombre" to nombre,
                "peso" to peso,
                "series" to 0,
                "repeticiones" to 0,
                "historialSeries" to emptyList<Int>()
            )
            batch.set(docRef, datos)
        }

        btnGuardarRutinaIA.isEnabled = false
        batch.commit().addOnCompleteListener { task ->
            btnGuardarRutinaIA.isEnabled = true
            if (task.isSuccessful) {
                Toast.makeText(
                    this,
                    "Se guardaron ${ejerciciosSugeridos.size} ejercicios en tu lista",
                    Toast.LENGTH_SHORT
                ).show()
                btnGuardarRutinaIA.visibility = View.GONE
            } else {
                Toast.makeText(this, getString(R.string.err_firestore), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun volverLista(view: View) {
        finish()
    }
}