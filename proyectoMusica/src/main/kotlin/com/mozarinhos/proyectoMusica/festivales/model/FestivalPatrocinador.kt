/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.model

// Tabla  intermedia FESTIVALES_PATROCINADORES (principal - secundaria).
// Clave primaria compuesta: (id_festival, id_patrocinador).
data class FestivalPatrocinador(
    var idFestival: Int = 0,
    var idPatrocinador: Int = 0,
    var importe: Double = 0.0            // Dinero que aporta el patrocinador a ESE festival (€)
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class FestivalPatrocinadorVista(
    val idFestival: Int,
    val nombreFestival: String,
    val idPatrocinador: Int,
    val nombrePatrocinador: String,
    val sector: String,
    val importe: Double
)
