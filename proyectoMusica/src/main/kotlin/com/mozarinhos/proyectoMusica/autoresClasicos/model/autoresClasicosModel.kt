package com.mozarinhos.proyectoMusica.autoresClasicos.model





data class autoresClasicosModel(
    val id: Int? = null,
    val nombre: String = "",
    val fechaNacimiento: String = "",
    val obrasFamosas: String = "",
    val imagen: String = "Sin imagen"
) {
    fun tieneImagenValida(): Boolean {
        return imagen.isNotBlank() &&
                !imagen.equals("Sin imagen", ignoreCase = true) &&
                (imagen.startsWith("http://") || imagen.startsWith("https://"))
    }

    fun obtenerInicial(): String {
        return nombre.trim().firstOrNull()?.uppercase() ?: "?"
    }
}

data class AuditorioOption(
    val id: Int,
    val nombre: String,
    val ciudad: String,
    val horaConcierto: String
)

data class FestivalOption(
    val id: Int,
    val nombre: String,
    val ciudad: String
)

data class AutorAuditorioDetalle(
    val idAutor: Int,
    val idAuditorio: Int,
    val nombreAuditorio: String,
    val ciudadAuditorio: String,
    val horaConcierto: String,
    val obraInterpretada: String
)

data class AuditorioFestivalDetalle(
    val idFestival: Int,
    val nombreFestival: String,
    val ciudadFestival: String,
    val idAuditorio: Int,
    val nombreAuditorio: String,
    val ciudadAuditorio: String,
    val conciertosFestivalAuditorio: Int
)