/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

data class Instrumento(
    val id_instrumento: Int = 0,
    val nombre: String = "",
    val familia: String = "",
    val anio: Int = 0,
    val pesoKg: Double = 0.0,
    val foto: String? = null
)
