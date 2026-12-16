/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import com.mozarinhos.proyectoMusica.instrumentos.repository.InstrumentoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.time.LocalDate
import java.time.LocalTime

// SERVICIO: lógica de la aplicación (validar, decidir crear o modificar,
// borrar sin dejar huérfanos e importar el CSV). Usa el repositorio.
@Service
class InstrumentoService(private val repo: InstrumentoRepository) {

    // Ruta relativa a src/main/resources/data/ (nunca absoluta)
    private val rutaCsv: Path = Paths.get("src", "main", "resources", "data", "instrumentos", "instrumentos.csv")

    // Valores del desplegable de Familia
    val familias = listOf("Cuerda", "Viento", "Percusion", "Teclado", "Electrónico")

    // Devuelve todos los registros para el listado
    fun listar(): List<Instrumento> = repo.findAll()

    // Busca un registro; null si no existe
    fun buscar(id: Int): Instrumento? = repo.findById(id)

    // Devuelve un mensaje de error si algún dato no es válido, o null si todo está bien
    fun validar(x: Instrumento): String? {
        if (x.nombre.isBlank()) return "Nombre no puede estar vacío."
        if (x.familia.isBlank()) return "Familia no puede estar vacío."
        if (x.familia !in familias) return "Elige un valor de la lista en Familia."
        if (x.anio < 0) return "Año de origen no puede ser negativo."
        if (x.peso < 0) return "Peso (kg) no puede ser negativo."
        if (x.foto.contains("/") || x.foto.contains("\\")) return "En foto escribe solo el nombre del archivo."
        return null
    }

    // id = 0 -> alta nueva; id > 0 -> modificar (el ID no se toca)
    fun guardar(x: Instrumento) {
        x.nombre = x.nombre.trim()
        x.familia = x.familia.trim()
        x.foto = x.foto.trim()
        if (x.id == 0) repo.insert(x) else repo.update(x)
    }

    // Cuántas filas de las tablas intermedias se borrarían junto a este registro
    fun contarRelaciones(id: Int): Int = repo.contarTiendasInstrumentos(id) + repo.contarInstrumentosBanda(id)

    // Borra primero las filas de las intermedias para no dejar huérfanos.
    // @Transactional: o se hacen todos los DELETE o ninguno
    @Transactional
    fun borrar(id: Int): Boolean {
        repo.deleteTiendasInstrumentos(id)
        repo.deleteInstrumentosBanda(id)
        return repo.deleteById(id) > 0
    }

    // Importa el CSV (separado por ; y sin cabecera) con Kotlin-CSV y java.nio.file.
    // Primero se lee y valida todo; si algo falla no se toca la BD.
    // Después se vacían las intermedias que dependen de esta tabla y se reemplaza la tabla.
    @Transactional
    fun importarCsv(): Int {
        if (!Files.exists(rutaCsv)) throw IllegalStateException("No se encuentra el archivo " + rutaCsv)
        val filas = Files.newInputStream(rutaCsv).use { entrada ->
            csvReader { delimiter = ';' }.readAll(entrada)
        }
        val registros = filas.mapIndexed { i, fila ->
            try {
                if (fila.size < 6) throw IllegalArgumentException()
                Instrumento(
                    id = fila[0].trim().toInt(),
                    nombre = fila[1].trim(),
                    familia = fila[2].trim(),
                    anio = fila[3].trim().toInt(),
                    peso = fila[4].trim().toDouble(),
                    foto = fila[5].trim()
                )
            } catch (e: Exception) {
                throw IllegalStateException("Error en la línea " + (i + 1) + " de instrumentos.csv.")
            }
        }
        repo.deleteAllTiendasInstrumentos()
        repo.deleteAllInstrumentosBanda()
        repo.deleteAll()
        registros.forEach { repo.insertConId(it) }
        return registros.size
    }
}
