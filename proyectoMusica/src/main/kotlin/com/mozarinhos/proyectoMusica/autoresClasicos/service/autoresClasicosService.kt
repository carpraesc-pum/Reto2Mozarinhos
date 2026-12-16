package com.mozarinhos.proyectoMusica.autoresClasicos.service



import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestivalDetalle
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioOption
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorioDetalle
import com.mozarinhos.proyectoMusica.autoresClasicos.model.FestivalOption
import com.mozarinhos.proyectoMusica.autoresClasicos.model.autoresClasicosModel
import com.mozarinhos.proyectoMusica.autoresClasicos.repositorio.autoresClasicosRepositorio
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.time.Year



@Service
class autoresClasicosService(
    private val repositorio: autoresClasicosRepositorio
) {

    // --- CRUD Autores Clásicos ---

    fun listar(texto: String?): List<autoresClasicosModel> {
        return repositorio.listarAutores(texto)
    }

    fun buscarPorId(id: Int): autoresClasicosModel? {
        return repositorio.consultarAutorPorId(id)
    }

    fun guardar(autor: autoresClasicosModel): Boolean {
        val autorValidado = validarYNormalizar(autor)
        return if (autorValidado.id == null) {
            repositorio.insertarAutor(autorValidado)
        } else {
            repositorio.actualizarAutor(autorValidado)
        }
    }

    fun eliminar(id: Int): Boolean {
        return repositorio.eliminarAutorYRelaciones(id)
    }

    fun importarCsv(archivo: MultipartFile): Int {
        if (archivo.isEmpty) {
            throw IllegalArgumentException("Debes seleccionar un archivo CSV válido.")
        }
        return repositorio.importarDesdeCSV(archivo.inputStream)
    }

    // --- Relación Autores Clásicos <-> Auditorios ---

    fun listarAuditorios(): List<AuditorioOption> {
        return repositorio.listarAuditoriosDisponibles()
    }

    fun listarConciertosDeAutor(idAutor: Int): List<AutorAuditorioDetalle> {
        return repositorio.listarAuditoriosDeAutor(idAutor)
    }

    fun vincularAutorAuditorio(idAutor: Int, idAuditorio: Int, obraInterpretada: String): Boolean {
        val obraLimpia = obraInterpretada.trim()
        if (obraLimpia.isEmpty()) {
            throw IllegalArgumentException("Debes indicar la obra que se interpreta en ese auditorio.")
        }
        return repositorio.asignarAuditorioAAutor(idAutor, idAuditorio, obraLimpia)
    }

    fun desvincularAutorAuditorio(idAutor: Int, idAuditorio: Int): Boolean {
        return repositorio.eliminarAuditorioDeAutor(idAutor, idAuditorio)
    }

    // --- Relación Auditorios <-> Festivales ---

    fun listarFestivales(): List<FestivalOption> {
        return repositorio.listarFestivalesDisponibles()
    }

    fun listarAuditoriosFestivales(): List<AuditorioFestivalDetalle> {
        return repositorio.listarAuditoriosFestivales()
    }

    fun vincularAuditorioFestival(idFestival: Int, idAuditorio: Int, conciertos: Int): Boolean {
        if (conciertos <= 0) {
            throw IllegalArgumentException("El número de conciertos debe ser mayor que 0.")
        }
        return repositorio.asignarAuditorioAFestival(idFestival, idAuditorio, conciertos)
    }

    fun desvincularAuditorioFestival(idFestival: Int, idAuditorio: Int): Boolean {
        return repositorio.eliminarAuditorioDeFestival(idFestival, idAuditorio)
    }

    // --- Validaciones de consola adaptadas a web ---

    private fun validarYNormalizar(autor: autoresClasicosModel): autoresClasicosModel {
        val regexTieneLetras = Regex(".*[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ].*")
        val regexAnio = Regex("\\b(\\d{4})\\b")
        val anioActual = Year.now().value

        val nombreLimpio = autor.nombre.trim()
        if (nombreLimpio.isEmpty() || nombreLimpio.toDoubleOrNull() != null || !regexTieneLetras.matches(nombreLimpio)) {
            throw IllegalArgumentException("El nombre debe contener palabras descriptivas válidas.")
        }

        val fechaLimpia = autor.fechaNacimiento.trim()
        val anio = regexAnio.find(fechaLimpia)?.groupValues?.get(1)?.toIntOrNull()
            ?: throw IllegalArgumentException("La fecha de nacimiento debe incluir un año de 4 cifras (ej. 1685 o 27 de enero de 1756).")

        if (anio > anioActual) {
            throw IllegalArgumentException("El año de nacimiento ($anio) no puede ser futuro al año actual ($anioActual).")
        }

        val obrasLimpias = autor.obrasFamosas.trim()
        if (obrasLimpias.isEmpty() || obrasLimpias.toDoubleOrNull() != null || !regexTieneLetras.matches(obrasLimpias)) {
            throw IllegalArgumentException("Las obras famosas deben contener texto descriptivo válido.")
        }

        val imgRaw = autor.imagen.trim()
        val opcionesSinImagen = setOf("", "no", "ninguna", "sin imagen", "no hay", "null")
        val imagenFinal = if (imgRaw.lowercase() in opcionesSinImagen) {
            "Sin imagen"
        } else if ((imgRaw.startsWith("http://") || imgRaw.startsWith("https://")) && !imgRaw.contains(" ") && imgRaw.length > 10) {
            imgRaw
        } else {
            throw IllegalArgumentException("La imagen debe ser una URL válida (http:// o https://) o dejarse vacía.")
        }

        return autor.copy(
            nombre = nombreLimpio,
            fechaNacimiento = fechaLimpia,
            obrasFamosas = obrasLimpias,
            imagen = imagenFinal
        )
    }
}