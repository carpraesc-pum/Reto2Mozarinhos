/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

// Tabla intermedia TIENDAS_PATROCINADORES (Tienda - Patrocinador).
// Clave primaria compuesta: (id_tienda, id_patrocinador); nunca autoincremental.
data class TiendaPatrocinador(
    var idTienda: Int = 0,
    var idPatrocinador: Int = 0,
    var importe: Double = 0.0
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class TiendaPatrocinadorVista(
    val idTienda: Int,
    val nombreTienda: String,
    val idPatrocinador: Int,
    val nombrePatrocinador: String,
    val importe: Double
)

// Opción de un <select>: solo id y nombre
data class OpcionTiendaPatrocinador(
    val id: Int,
    val nombre: String
)
