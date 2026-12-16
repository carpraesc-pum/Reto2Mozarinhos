package com.mozarinhos.proyectoMusica.bandas.modelo

data class Bandas(
    val id: Int = 0,
    val nombre: String,
    val genero: String,
    val ano_fundacion: Int,
    val ventas_millones: Double? = null
)