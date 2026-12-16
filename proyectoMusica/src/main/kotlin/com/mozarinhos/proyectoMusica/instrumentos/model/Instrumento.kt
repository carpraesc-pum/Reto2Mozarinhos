/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.model

// MODELO: representa una fila de la tabla INSTRUMENTOS. Solo guarda datos, no tiene lógica.
// Todos los campos tienen valor por defecto para que el formulario (th:object) pueda crear uno vacío.
data class Instrumento(
    var id: Int = 0,
    var nombre: String = "",
    var familia: String = "",
    var anio: Int = 0,
    var peso: Double = 0.0,
    var foto: String = ""
)
