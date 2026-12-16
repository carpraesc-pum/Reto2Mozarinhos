/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

data class Venta(val idInstrumento: Int = 0, val idTienda: Int = 0, val cantidad: Int = 1)

data class VentaDetalle(
    val idInstrumento: Int, val idTienda: Int, val instrumento: String,
    val familia: String, val tienda: String, val ciudad: String, val cantidad: Int, val precio: Double
)
