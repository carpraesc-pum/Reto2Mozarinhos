/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.model

// Tabla intermedia AUDITORIOS_FESTIVALES (Auditorio - Festival).
// Clave primaria compuesta: (id_auditorio, id_festival); nunca autoincremental.
data class AuditorioFestival(
    var idAuditorio: Int = 0,
    var idFestival: Int = 0,
    var conciertos: Int = 0
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class AuditorioFestivalVista(
    val idAuditorio: Int,
    val nombreAuditorio: String,
    val idFestival: Int,
    val nombreFestival: String,
    val conciertos: Int
)

// Opción de un <select>: solo id y nombre
data class OpcionAuditorioFestival(
    val id: Int,
    val nombre: String
)
