/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Tabla  intermedia nueva FESTIVALES_BANDAS (mi principal - principal de Fabio).
// Clave primaria compuesta: (id_festival, id_banda).
data class FestivalBanda(
    var idFestival: Int = 0,
    var idBanda: Int = 0,
    var fechaActuacion: String = "",     // Formato yyyy-MM-dd (input type="date")
    var cache: Double = 0.0              // Lo que cobra la banda por actuar en ese festival (€)
)

// Fila del listado: resultado del JOIN con FESTIVALES y BANDAS.
data class FestivalBandaVista(
    val idFestival: Int,
    val nombreFestival: String,
    val idBanda: Int,
    val nombreBanda: String,
    val fechaActuacion: String,
    val cache: Double
) {
    // Fecha en formato dd/MM/yyyy para mostrarla en las vistas y en el PDF
    val fechaFormateada: String
        get() = try {
            LocalDate.parse(fechaActuacion).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            fechaActuacion
        }
}

// Opción del <select> de bandas (solo lo que necesito de la tabla de Fabio).
data class BandaOpcion(
    val id: Int,
    val nombre: String
)
