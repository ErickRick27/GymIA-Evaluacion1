package com.example.gymia

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EjercicioAdapter(
    private val listaEjercicios: MutableList<Ejercicio>
) : RecyclerView.Adapter<EjercicioAdapter.EjercicioViewHolder>() {

    class EjercicioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtItemNombre: TextView = itemView.findViewById(R.id.txtItemNombre)
        val txtItemPeso: TextView = itemView.findViewById(R.id.txtItemPeso)
        val txtItemSeries: TextView = itemView.findViewById(R.id.txtItemSeries)
        val btnSumarRep: Button = itemView.findViewById(R.id.btnSumarRep)
        val btnAgregarSerie: Button = itemView.findViewById(R.id.btnAgregarSerie)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(vista)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        val item = listaEjercicios[position]
        val context = holder.itemView.context

        holder.txtItemNombre.text = item.nombre
        holder.txtItemPeso.text = context.getString(R.string.formato_peso, item.peso)
        holder.txtItemSeries.text = "Series: ${item.series} · Reps actuales: ${item.repeticiones}"

        holder.btnAgregarSerie.visibility = if (item.repeticiones >= 1) View.VISIBLE else View.GONE

        // +1 suma una repetición y actualiza Firestore
        holder.btnSumarRep.setOnClickListener {
            val posActual = holder.bindingAdapterPosition
            if (posActual == RecyclerView.NO_POSITION) return@setOnClickListener

            val ejercicio = listaEjercicios[posActual]
            val nuevasReps = ejercicio.repeticiones + 1
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("ejercicios").document(ejercicio.id)
                .update("repeticiones", nuevasReps)
                .addOnSuccessListener {
                    ejercicio.repeticiones = nuevasReps
                    notifyItemChanged(posActual)
                }
                .addOnFailureListener {
                    Toast.makeText(context, R.string.err_firestore, Toast.LENGTH_SHORT).show()
                }
        }

        // Agregar serie guarda las reps de esa serie, suma 1 serie y reinicia reps a 0
        holder.btnAgregarSerie.setOnClickListener {
            val posActual = holder.bindingAdapterPosition
            if (posActual == RecyclerView.NO_POSITION) return@setOnClickListener

            val ejercicio = listaEjercicios[posActual]
            if (ejercicio.repeticiones < 1) return@setOnClickListener

            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener
            val nuevasSeries = ejercicio.series + 1
            val nuevoHistorial = ejercicio.historialSeries.toMutableList().apply {
                add(ejercicio.repeticiones)
            }

            FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid)
                .collection("ejercicios").document(ejercicio.id)
                .update(
                    mapOf(
                        "series" to nuevasSeries,
                        "repeticiones" to 0,
                        "historialSeries" to nuevoHistorial
                    )
                )
                .addOnSuccessListener {
                    ejercicio.series = nuevasSeries
                    ejercicio.repeticiones = 0
                    ejercicio.historialSeries.clear()
                    ejercicio.historialSeries.addAll(nuevoHistorial)
                    notifyItemChanged(posActual)
                    Toast.makeText(context, "Serie $nuevasSeries registrada", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(context, R.string.err_firestore, Toast.LENGTH_SHORT).show()
                }
        }

        // Abrir detalle enviando el desglose de series y repeticiones
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalleRutinaActivity::class.java).apply {
                putExtra("id", item.id)
                putExtra("nombre", item.nombre)
                putExtra("peso", item.peso)
                putExtra("series", item.series)
                putExtra("repeticiones", item.repeticiones)
                putIntegerArrayListExtra("historialSeries", ArrayList(item.historialSeries))
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listaEjercicios.size
}