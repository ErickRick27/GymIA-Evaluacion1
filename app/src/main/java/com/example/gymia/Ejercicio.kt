package com.example.gymia

data class Ejercicio(
    val id: String,
    val nombre: String,
    val peso: String,
    var series: Int,
    var repeticiones: Int = 0,
    val historialSeries: MutableList<Int> = mutableListOf()
)