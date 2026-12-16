/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

// MODELO: representa una fila de la tabla TIENDAS. Solo guarda datos, no tiene lógica.
// Todos los campos tienen valor por defecto para que el formulario (th:object) pueda crear uno vacío.
data class Tienda(
    var id: Int = 0,
    var nombre: String = "",
    var ciudad: String = "",
    var anioApertura: Int = 0,
    var email: String = "",
    var foto: String = ""
)
