/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

// Tabla intermedia TIENDAS_INSTRUMENTOS (Tienda - Instrumento).
// Clave primaria compuesta: (id_tienda, id_instrumento); nunca autoincremental.
data class TiendaInstrumento(
    var idTienda: Int = 0,
    var idInstrumento: Int = 0,
    var precio: Double = 0.0,
    var stock: Int = 0
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class TiendaInstrumentoVista(
    val idTienda: Int,
    val nombreTienda: String,
    val idInstrumento: Int,
    val nombreInstrumento: String,
    val precio: Double,
    val stock: Int
)

// Opción de un <select>: solo id y nombre
data class OpcionTiendaInstrumento(
    val id: Int,
    val nombre: String
)
