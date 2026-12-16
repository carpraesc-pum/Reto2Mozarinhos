/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.services

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.festivales.model.Festival
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalBandaRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalPatrocinadorRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

// SERVICIO: lógica de la aplicación (validar, decidir crear o modificar, borrar sin huérfanos). Usa los repositorios
@Service
class FestivalService(
    private val festivalRepository: FestivalRepository,
    private val festivalPatrocinadorRepository: FestivalPatrocinadorRepository,
    private val festivalBandaRepository: FestivalBandaRepository
) {

    // Ruta relativa a src/main/resources/data/ (nunca absoluta)
    private val rutaCsv: Path = Paths.get("src", "main", "resources", "data", "festivales", "festivales.csv")

    // Valores del desplegable de categoría
    val categorias = listOf("Pop/Indie", "Rock", "Electrónica", "Urbano", "Mixto")

    // Devuelve todos los registros para el listado
    fun listar(): List<Festival> = festivalRepository.findAll()

    // Busca un registro; null si no existe
    fun buscar(id: Int): Festival? = festivalRepository.findById(id)

    // Devuelve un mensaje de error si algún dato no es válido, o null si todo está bien
    fun validar(festival: Festival): String? {
        if (festival.nombre.isBlank()) return "El nombre no puede estar vacío."
        if (festival.ciudad.isBlank()) return "La ciudad no puede estar vacía."
        if (festival.asistentes < 0) return "Los asistentes no pueden ser negativos."
        if (festival.precioAbono < 0) return "El precio del abono no puede ser negativo."
        if (festival.categoria !in categorias) return "Elige una categoría de la lista."
        if (festival.descripcion.isBlank()) return "La descripción no puede estar vacía."
        if (festival.foto.contains("/") || festival.foto.contains("\\")) {
            return "En foto escribe solo el nombre del archivo (por ejemplo: arenalSound.png)."
        }
        return null
    }

    // id = 0 -> alta nueva; id > 0 -> modificar (el ID no se toca)
    fun guardar(festival: Festival) {
        festival.nombre = festival.nombre.trim()
        festival.ciudad = festival.ciudad.trim()
        festival.descripcion = festival.descripcion.trim()
        festival.foto = festival.foto.trim()
        if (festival.id == 0) festivalRepository.insert(festival) else festivalRepository.update(festival)
    }

    // Cuántas relaciones se borrarían junto al festival (para avisar en la confirmación)
    fun contarRelaciones(id: Int): Triple<Int, Int, Int> =
        Triple(
            festivalPatrocinadorRepository.findVistaByFestival(id).size,
            festivalBandaRepository.findVistaByFestival(id).size,
            festivalRepository.contarAuditoriosDeFestival(id)
        )

    // Borra primero las filas de las intermedias para no dejar huérfanos.
    // @Transactional: o se hacen todos los DELETE o ninguno (si algo falla, se deshace todo)
    @Transactional
    fun borrar(id: Int): Boolean {
        festivalPatrocinadorRepository.deleteByFestival(id)
        festivalBandaRepository.deleteByFestival(id)
        festivalRepository.deleteAuditoriosDeFestival(id)
        return festivalRepository.deleteById(id) > 0
    }

    // Importa el CSV (separado por ;). Primero se lee y valida todo; si algo falla
    // se lanza excepción y no se toca la BD. Si todo va bien, se vacían las
    // intermedias que apuntan a festivales y se reemplaza la tabla (todo en una transacción).
    // Files/Path = java.nio.file; csvReader = librería Kotlin-CSV; readAllWithHeader da cada fila como mapa columna -> valor
    @Transactional
    fun importarCsv(): Int {
        if (!Files.exists(rutaCsv)) {
            throw IllegalStateException("No se encuentra el archivo $rutaCsv")
        }

        val filas = Files.newInputStream(rutaCsv).use { entrada ->
            csvReader { delimiter = ';' }.readAllWithHeader(entrada)
        }

        val festivales = filas.mapIndexed { i, fila ->
            try {
                Festival(
                    id = fila.getValue("id").trim().toInt(),
                    nombre = fila.getValue("nombre").trim(),
                    ciudad = fila.getValue("ciudad").trim(),
                    asistentes = fila.getValue("asistentes").trim().toInt(),
                    precioAbono = fila.getValue("precioAbono").trim().toDouble(),
                    categoria = fila.getValue("categoria").trim(),
                    descripcion = fila.getValue("descripcion").trim(),
                    foto = fila.getValue("foto").trim()
                )
            } catch (e: Exception) {
                throw IllegalStateException("Error en la línea ${i + 2} del CSV de festivales.")
            }
        }

        festivalPatrocinadorRepository.deleteAll()
        festivalBandaRepository.deleteAll()
        festivalRepository.deleteAllAuditoriosFestivales()
        festivalRepository.deleteAll()
        festivales.forEach { festivalRepository.insertConId(it) }
        return festivales.size
    }
}
