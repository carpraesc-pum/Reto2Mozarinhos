/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.modelo

// Tabla intermedia INSTRUMENTOS_BANDA (Banda - Instrumento).
// Clave primaria compuesta: (id_banda, id_instrumentos); nunca autoincremental.
data class InstrumentoBanda(
    var idBanda: Int = 0,
    var idInstrumento: Int = 0,
    var musico: String = ""
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class InstrumentoBandaVista(
    val idBanda: Int,
    val nombreBanda: String,
    val idInstrumento: Int,
    val nombreInstrumento: String,
    val musico: String
)

// Opción de un <select>: solo id y nombre
data class OpcionInstrumentoBanda(
    val id: Int,
    val nombre: String
)
