/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

data class Tienda(
    val id_tienda: Int = 0,
    val nombre: String = "",
    val ciudad: String = "",
    val anioApertura: Int = 0,
    val email: String = "",
    val foto: String? = null
)
