package com.example.gymia

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EjercicioAdapter(
    private val listaEjercicios: List<Ejercicio>,
    private val onClickFila: (Ejercicio) -> Unit
) : RecyclerView.Adapter<EjercicioAdapter.EjercicioViewHolder>() {

    class EjercicioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtItemNombre: TextView = itemView.findViewById(R.id.txtItemNombre)
        val txtItemPeso: TextView = itemView.findViewById(R.id.txtItemPeso)
        val txtItemSeries: TextView = itemView.findViewById(R.id.txtItemSeries)
        val btnSumarSerie: Button = itemView.findViewById(R.id.btnSumarSerie)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(vista)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        val ejercicio = listaEjercicios[position]
        val context = holder.itemView.context

        holder.txtItemNombre.text = ejercicio.nombre
        holder.txtItemPeso.text = context.getString(R.string.formato_peso, ejercicio.peso)
        holder.txtItemSeries.text = context.getString(R.string.formato_series, ejercicio.series)

        holder.btnSumarSerie.setOnClickListener {
            ejercicio.series += 1
            holder.txtItemSeries.text = context.getString(R.string.formato_series, ejercicio.series)
        }

        holder.itemView.setOnClickListener {
            onClickFila(ejercicio)
        }
    }

    override fun getItemCount(): Int = listaEjercicios.size
}
