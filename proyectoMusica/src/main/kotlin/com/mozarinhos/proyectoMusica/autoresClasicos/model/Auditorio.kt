/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.model

// MODELO: representa una fila de la tabla AUDITORIOS. Solo guarda datos, no tiene lógica.
// Todos los campos tienen valor por defecto para que el formulario (th:object) pueda crear uno vacío.
data class Auditorio(
    var id: Int = 0,
    var nombre: String = "",
    var ciudad: String = "",
    var horaConcierto: String = "",
    var foto: String = ""
)
