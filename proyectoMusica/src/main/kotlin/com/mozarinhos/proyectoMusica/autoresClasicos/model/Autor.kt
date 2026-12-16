/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.model

// MODELO: representa una fila de la tabla AUTORES_CLASICOS. Solo guarda datos, no tiene lógica.
// Todos los campos tienen valor por defecto para que el formulario (th:object) pueda crear uno vacío.
data class Autor(
    var id: Int = 0,
    var nombre: String = "",
    var fechaNacimiento: String = "",
    var obrasFamosas: String = "",
    var imagen: String = ""
)
