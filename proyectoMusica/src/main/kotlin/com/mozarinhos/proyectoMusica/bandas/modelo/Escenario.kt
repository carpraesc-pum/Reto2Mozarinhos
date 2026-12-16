/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.modelo

// MODELO: representa una fila de la tabla ESCENARIOS. Solo guarda datos, no tiene lógica.
// Todos los campos tienen valor por defecto para que el formulario (th:object) pueda crear uno vacío.
data class Escenario(
    var id: Int = 0,
    var nombre: String = "",
    var aforoDisponible: Int = 0,
    var precioAlquiler: Double = 0.0,
    var foto: String = ""
)
