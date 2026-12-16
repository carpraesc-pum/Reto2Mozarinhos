package com.mozarinhos.proyectoMusica.instrumentos.model

/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */


class TiendaPatrocinador {
    var idTienda: Int = 0
    var idPatrocinador: Int = 0
    var importe: Double = 0.0
}

data class TiendaPatrocinadorDetalle(
    val idTienda: Int,
    val idPatrocinador: Int,
    val tienda: String,
    val patrocinador: String,
    val importe: Double
)
