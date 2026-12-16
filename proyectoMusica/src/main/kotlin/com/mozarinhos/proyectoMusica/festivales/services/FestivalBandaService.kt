/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.services

import com.mozarinhos.proyectoMusica.festivales.model.BandaOpcion
import com.mozarinhos.proyectoMusica.festivales.model.FestivalBanda
import com.mozarinhos.proyectoMusica.festivales.model.FestivalBandaVista
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalBandaRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalRepository
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeParseException

// SERVICIO:  lógica de la aplicación (validar, decidir crear o modificar, borrar sin huérfanos). Usa los repositorios
@Service
class FestivalBandaService(
    private val festivalBandaRepository: FestivalBandaRepository,
    private val festivalRepository: FestivalRepository
) {

    // Devuelve todos los registros para el listado
    fun listar(): List<FestivalBandaVista> = festivalBandaRepository.findAllVista()

    // Solo los de un festival (para su página de detalle)
    fun listarPorFestival(idFestival: Int): List<FestivalBandaVista> =
        festivalBandaRepository.findVistaByFestival(idFestival)

    // Lista de bandas (id y nombre) para el <select>
    fun bandas(): List<BandaOpcion> = festivalBandaRepository.findBandas()

    // Busca un registro; null si no existe
    fun buscar(idFestival: Int, idBanda: Int): FestivalBanda? = festivalBandaRepository.findById(idFestival, idBanda)

    // Nombre del festival a partir de su ID (para mostrar nombres, no IDs)
    fun nombreFestival(id: Int): String = festivalRepository.findById(id)?.nombre ?: "-"
    // Nombre de la banda a partir de su ID
    fun nombreBanda(id: Int): String = bandas().find { it.id == id }?.nombre ?: "-"

    // Comprueba que festival y el otro elemento existen y que la relación no está repetida
    fun validarAlta(fb: FestivalBanda): String? {
        if (festivalRepository.findById(fb.idFestival) == null) return "Elige un festival de la lista."
        if (!festivalBandaRepository.existeBanda(fb.idBanda)) return "Elige una banda de la lista."
        if (buscar(fb.idFestival, fb.idBanda) != null) {
            return "Esa banda ya actúa en ese festival. Modifica la fecha o el caché desde el listado."
        }
        return validarDatos(fb)
    }

    // Comprueba que la fecha es válida (yyyy-MM-dd) y que el caché no es negativo
    fun validarDatos(fb: FestivalBanda): String? {
        try {
            LocalDate.parse(fb.fechaActuacion)
        } catch (e: DateTimeParseException) {
            return "Introduce una fecha de actuación válida."
        }
        if (fb.cache < 0) return "El caché no puede ser negativo."
        return null
    }

    // Inserta la relación nueva
    fun crear(fb: FestivalBanda) = festivalBandaRepository.insert(fb)

    // Cambia solo el atributo propio; true si existía la fila
    fun modificar(fb: FestivalBanda): Boolean = festivalBandaRepository.updateDatos(fb) > 0

    // Borra; devuelve true si existía
    fun borrar(idFestival: Int, idBanda: Int): Boolean = festivalBandaRepository.delete(idFestival, idBanda) > 0
}
