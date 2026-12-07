package com.example.gymia

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

class ListaRutinasActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var rvEjercicios: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_rutinas)

        auth = FirebaseAuth.getInstance()
        rvEjercicios = findViewById(R.id.rvEjercicios)

        val ejercicios = listOf(
            Ejercicio("Press de banca plano", "60 kg", 4),
            Ejercicio("Sentadilla libre con barra", "80 kg", 4),
            Ejercicio("Jalón al pecho en polea", "45 kg", 3),
            Ejercicio("Press militar con mancuernas", "18 kg", 3),
            Ejercicio("Curl de bíceps con barra Z", "25 kg", 3),
            Ejercicio("Peso muerto rumano", "70 kg", 4)
        )

        rvEjercicios.layoutManager = LinearLayoutManager(this)
        rvEjercicios.adapter = EjercicioAdapter(ejercicios) { ejercicio ->
            val intent = Intent(this, DetalleRutinaActivity::class.java)
            intent.putExtra("nombre", ejercicio.nombre)
            intent.putExtra("peso", ejercicio.peso)
            intent.putExtra("series", ejercicio.series)
            startActivity(intent)
        }
    }

    fun abrirAgregar(view: View) {
        startActivity(Intent(this, AgregarRutinaActivity::class.java))
    }

    fun abrirIA(view: View) {
        startActivity(Intent(this, IaRutinaActivity::class.java))
    }

    fun cerrarSesion(view: View) {
        auth.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
