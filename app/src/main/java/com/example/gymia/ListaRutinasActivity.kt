package com.example.gymia

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaRutinasActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var rvEjercicios: RecyclerView
    private lateinit var adapter: EjercicioAdapter
    private val listaEjercicios = mutableListOf<Ejercicio>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista_rutinas)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        rvEjercicios = findViewById(R.id.rvEjercicios)
        rvEjercicios.layoutManager = LinearLayoutManager(this)
        adapter = EjercicioAdapter(listaEjercicios)
        rvEjercicios.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        cargarEjercicios()
    }

    private fun cargarEjercicios() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("usuarios").document(uid)
            .collection("ejercicios")
            .orderBy("nombre")
            .get()
            .addOnSuccessListener { result ->
                listaEjercicios.clear()
                for (doc in result) {
                    val nombre = doc.getString("nombre") ?: ""
                    val peso = doc.getString("peso") ?: ""
                    val series = (doc.getLong("series") ?: 0L).toInt()
                    val repeticiones = (doc.getLong("repeticiones") ?: 0L).toInt()
                    val historialRaw = doc.get("historialSeries") as? List<*>
                    val historial = historialRaw?.mapNotNull { (it as? Number)?.toInt() }?.toMutableList()
                        ?: mutableListOf()

                    listaEjercicios.add(Ejercicio(doc.id, nombre, peso, series, repeticiones, historial))
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, R.string.err_firestore, Toast.LENGTH_SHORT).show()
            }
    }

    fun abrirAgregar(view: View) {
        startActivity(Intent(this, AgregarRutinaActivity::class.java))
    }

    fun volverLobby(view: View) {
        finish()
    }
}