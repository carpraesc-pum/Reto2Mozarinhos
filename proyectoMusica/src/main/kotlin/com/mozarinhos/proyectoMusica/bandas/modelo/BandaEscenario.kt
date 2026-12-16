/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.modelo

// Tabla intermedia BANDAS_ESCENARIOS (Banda - Escenario).
// Clave primaria compuesta: (id_banda, id_escenario); nunca autoincremental.
data class BandaEscenario(
    var idBanda: Int = 0,
    var idEscenario: Int = 0,
    var entradas: Int = 0
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class BandaEscenarioVista(
    val idBanda: Int,
    val nombreBanda: String,
    val idEscenario: Int,
    val nombreEscenario: String,
    val entradas: Int
)

// Opción de un <select>: solo id y nombre
data class OpcionBandaEscenario(
    val id: Int,
    val nombre: String
)
