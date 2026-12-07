package com.example.gymia

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AgregarRutinaActivity : AppCompatActivity() {

    private lateinit var spGrupoMuscular: Spinner
    private lateinit var edtBuscarEjercicio: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_rutina)

        spGrupoMuscular = findViewById(R.id.spGrupoMuscular)
        edtBuscarEjercicio = findViewById(R.id.edtBuscarEjercicio)
    }

    fun buscarEjercicio(view: View) {
        val texto = edtBuscarEjercicio.text.toString().trim()
        if (texto.isEmpty()) {
            edtBuscarEjercicio.error = getString(R.string.err_campo_vacio)
            edtBuscarEjercicio.requestFocus()
            return
        }

        val grupo = spGrupoMuscular.selectedItem.toString()
        val mensaje = getString(R.string.toast_busqueda, texto, grupo)
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    fun volverLista(view: View) {
        finish()
    }
}
