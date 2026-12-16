/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.model

// Tabla intermedia AUDITORIOS_AUTORES_CLASICOS (Autor - Auditorio).
// Clave primaria compuesta: (id_autores_clasicos, id_auditorios); nunca autoincremental.
data class AutorAuditorio(
    var idAutor: Int = 0,
    var idAuditorio: Int = 0,
    var obraInterpretada: String = ""
)

// Fila del listado: resultado del JOIN, con los nombres reales en vez de los IDs.
data class AutorAuditorioVista(
    val idAutor: Int,
    val nombreAutor: String,
    val idAuditorio: Int,
    val nombreAuditorio: String,
    val obraInterpretada: String
)

// Opción de un <select>: solo id y nombre
data class OpcionAutorAuditorio(
    val id: Int,
    val nombre: String
)
