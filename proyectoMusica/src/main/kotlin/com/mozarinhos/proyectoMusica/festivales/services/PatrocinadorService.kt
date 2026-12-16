/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.services

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinadorVista
import com.mozarinhos.proyectoMusica.festivales.model.Patrocinador
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalPatrocinadorRepository
import com.mozarinhos.proyectoMusica.festivales.repository.PatrocinadorRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

// SERVICIO: lógica de la aplicación (validar, decidir crear o modificar, borrar sin huérfanos). Usa los repositorios
@Service
class PatrocinadorService(
    private val patrocinadorRepository: PatrocinadorRepository,
    private val festivalPatrocinadorRepository: FestivalPatrocinadorRepository
) {

    private val rutaCsv: Path = Paths.get("src", "main", "resources", "data", "festivales", "patrocinadores.csv")

    val sectores = listOf("Bebidas", "Telecomunicaciones", "Banca", "Automoción", "Moda", "Tecnología", "Otros")

    // Devuelve todos los registros para el listado
    fun listar(): List<Patrocinador> = patrocinadorRepository.findAll()

    // Busca un registro; null si no existe
    fun buscar(id: Int): Patrocinador? = patrocinadorRepository.findById(id)

    // Festivales que patrocina (se muestran en su detalle)
    fun festivalesPatrocinados(id: Int): List<FestivalPatrocinadorVista> =
        festivalPatrocinadorRepository.findVistaByPatrocinador(id)

    // Devuelve un mensaje de error si algún dato no es válido, o null si todo está bien
    fun validar(p: Patrocinador): String? {
        if (p.nombre.isBlank()) return "El nombre no puede estar vacío."
        if (p.sector !in sectores) return "Elige un sector de la lista."
        if (p.pais.isBlank()) return "El país no puede estar vacío."
        if (p.aportacionAnual < 0) return "La aportación anual no puede ser negativa."
        if (p.foto.contains("/") || p.foto.contains("\\")) {
            return "En foto escribe solo el nombre del archivo (por ejemplo: vodafone.png)."
        }
        return null
    }

    // id = 0 -> alta nueva; id > 0 -> modificar (el ID no se toca)
    fun guardar(p: Patrocinador) {
        p.nombre = p.nombre.trim()
        p.pais = p.pais.trim()
        p.foto = p.foto.trim()
        if (p.id == 0) patrocinadorRepository.insert(p) else patrocinadorRepository.update(p)
    }

    // Cuántos patrocinios se borrarían junto al patrocinador (para avisar)
    fun contarPatrocinios(id: Int): Int =
        festivalPatrocinadorRepository.findVistaByPatrocinador(id).size + patrocinadorRepository.contarTiendasDePatrocinador(id)

    // Borra; devuelve true si existía
    // Borra sus patrocinios y luego el patrocinador. @Transactional: todo o nada
    @Transactional
    fun borrar(id: Int): Boolean {
        festivalPatrocinadorRepository.deleteByPatrocinador(id)
        patrocinadorRepository.deleteTiendasDePatrocinador(id)
        return patrocinadorRepository.deleteById(id) > 0
    }

    // Importa el CSV (;) con kotlin-csv. Lee y valida todo antes de tocar la BD
    @Transactional
    fun importarCsv(): Int {
        if (!Files.exists(rutaCsv)) {
            throw IllegalStateException("No se encuentra el archivo $rutaCsv")
        }

        val filas = Files.newInputStream(rutaCsv).use { entrada ->
            csvReader { delimiter = ';' }.readAllWithHeader(entrada)
        }

        val patrocinadores = filas.mapIndexed { i, fila ->
            try {
                Patrocinador(
                    id = fila.getValue("id").trim().toInt(),
                    nombre = fila.getValue("nombre").trim(),
                    sector = fila.getValue("sector").trim(),
                    pais = fila.getValue("pais").trim(),
                    aportacionAnual = fila.getValue("aportacionAnual").trim().toDouble(),
                    foto = fila.getValue("foto").trim()
                )
            } catch (e: Exception) {
                throw IllegalStateException("Error en la línea ${i + 2} del CSV de patrocinadores.")
            }
        }

        // Si se reemplazan los patrocinadores, sus patrocinios quedarían huérfanos
        festivalPatrocinadorRepository.deleteAll()
        patrocinadorRepository.deleteAllTiendasPatrocinadores()
        patrocinadorRepository.deleteAll()
        patrocinadores.forEach { patrocinadorRepository.insertConId(it) }
        return patrocinadores.size
    }
}
