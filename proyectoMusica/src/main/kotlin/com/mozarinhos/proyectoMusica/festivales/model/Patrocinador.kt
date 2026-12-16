/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.model

// MODELO:  representa una fila de la tabla. Solo guarda datos, no tiene lógica
// Tabla secundaria PATROCINADORES.
data class Patrocinador(
    var id: Int = 0,
    var nombre: String = "",
    var sector: String = "",
    var pais: String = "",
    var aportacionAnual: Double = 0.0,   // Presupuesto anual que dedica a patrocinios (€)
    var foto: String = ""                // Nombre del archivo en static/img/festivales/patrocinadores/
)
