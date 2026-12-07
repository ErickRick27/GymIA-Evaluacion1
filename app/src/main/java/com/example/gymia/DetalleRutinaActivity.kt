package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleRutinaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_rutina)

        val txtDetalleNombre: TextView = findViewById(R.id.txtDetalleNombre)
        val txtDetallePeso: TextView = findViewById(R.id.txtDetallePeso)
        val txtDetalleSeries: TextView = findViewById(R.id.txtDetalleSeries)

        val nombre = intent.getStringExtra("nombre") ?: getString(R.string.detalle_nombre_placeholder)
        val peso = intent.getStringExtra("peso") ?: "0 kg"
        val series = intent.getIntExtra("series", 0)

        txtDetalleNombre.text = nombre
        txtDetallePeso.text = getString(R.string.formato_peso, peso)
        txtDetalleSeries.text = getString(R.string.formato_series, series)
    }

    fun volverLista(view: View) {
        finish()
    }
}
