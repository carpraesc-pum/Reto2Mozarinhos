/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.services

import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinador
import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinadorVista
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalPatrocinadorRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalRepository
import com.mozarinhos.proyectoMusica.festivales.repository.PatrocinadorRepository
import org.springframework.stereotype.Service

// SERVICIO:  lógica de la aplicación (validar, decidir crear o modificar, borrar sin huérfanos). Usa los repositorios
@Service
class FestivalPatrocinadorService(
    private val festivalPatrocinadorRepository: FestivalPatrocinadorRepository,
    private val festivalRepository: FestivalRepository,
    private val patrocinadorRepository: PatrocinadorRepository
) {

    // Devuelve todos los registros para el listado
    fun listar(): List<FestivalPatrocinadorVista> = festivalPatrocinadorRepository.findAllVista()

    // Solo los de un festival (para su página de detalle)
    fun listarPorFestival(idFestival: Int): List<FestivalPatrocinadorVista> =
        festivalPatrocinadorRepository.findVistaByFestival(idFestival)

    // Busca un registro; null si no existe
    fun buscar(idFestival: Int, idPatrocinador: Int): FestivalPatrocinador? =
        festivalPatrocinadorRepository.findById(idFestival, idPatrocinador)

    // Nombres para mostrar en el formulario de edición (los IDs no se pueden cambiar)
    fun nombreFestival(id: Int): String = festivalRepository.findById(id)?.nombre ?: "-"
    // Nombre del patrocinador a partir de su ID
    fun nombrePatrocinador(id: Int): String = patrocinadorRepository.findById(id)?.nombre ?: "-"

    // Comprueba que festival y el otro elemento existen y que la relación no está repetida
    fun validarAlta(fp: FestivalPatrocinador): String? {
        if (festivalRepository.findById(fp.idFestival) == null) return "Elige un festival de la lista."
        if (patrocinadorRepository.findById(fp.idPatrocinador) == null) return "Elige un patrocinador de la lista."
        if (buscar(fp.idFestival, fp.idPatrocinador) != null) {
            return "Ese patrocinador ya patrocina ese festival. Modifica el importe desde el listado."
        }
        return validarImporte(fp)
    }

    // El importe tiene que ser mayor que 0
    fun validarImporte(fp: FestivalPatrocinador): String? =
        if (fp.importe <= 0) "El importe debe ser mayor que 0." else null

    // Inserta la relación nueva
    fun crear(fp: FestivalPatrocinador) = festivalPatrocinadorRepository.insert(fp)

    // Cambia solo el atributo propio; true si existía la fila
    fun modificar(fp: FestivalPatrocinador): Boolean = festivalPatrocinadorRepository.updateImporte(fp) > 0

    // Borra; devuelve true si existía
    fun borrar(idFestival: Int, idPatrocinador: Int): Boolean =
        festivalPatrocinadorRepository.delete(idFestival, idPatrocinador) > 0
}
