package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleRutinaActivity : AppCompatActivity() {

    private var ejercicioId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_rutina)

        ejercicioId = intent.getStringExtra("id") ?: ""
        val nombre = intent.getStringExtra("nombre") ?: ""
        val peso = intent.getStringExtra("peso") ?: ""
        val series = intent.getIntExtra("series", 0)
        val repsActuales = intent.getIntExtra("repeticiones", 0)
        val historial = intent.getIntegerArrayListExtra("historialSeries") ?: arrayListOf()

        findViewById<TextView>(R.id.txtDetalleNombre).text = nombre
        findViewById<TextView>(R.id.txtDetallePeso).text = getString(R.string.formato_peso, peso)
        findViewById<TextView>(R.id.txtDetalleSeries).text = "Total de series completadas: $series"

        val txtDesglose = findViewById<TextView>(R.id.txtDetalleDesglose)
        val textoSeries = if (historial.isEmpty()) {
            "Aún no has cerrado ninguna serie."
        } else {
            historial.mapIndexed { index, reps ->
                "• Serie ${index + 1}: $reps repeticiones"
            }.joinToString("\n")
        }

        txtDesglose.text = if (repsActuales > 0) {
            "$textoSeries\n\nSerie en curso: $repsActuales repeticiones sin cerrar"
        } else {
            textoSeries
        }
    }

    fun eliminarEjercicio(view: View) {
        if (ejercicioId.isEmpty()) return
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid)
            .collection("ejercicios").document(ejercicioId)
            .delete()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.toast_ejercicio_eliminado), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, getString(R.string.err_firestore), Toast.LENGTH_SHORT).show()
                }
            }
    }

    fun volverLista(view: View) {
        finish()
    }
}