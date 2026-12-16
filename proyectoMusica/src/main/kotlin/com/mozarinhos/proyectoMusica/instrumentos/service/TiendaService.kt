/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.instrumentos.model.Tienda
import com.mozarinhos.proyectoMusica.instrumentos.repository.TiendaRepository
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
class TiendaService(private val repo: TiendaRepository) {

    // Ruta relativa a src/main/resources/data/ (nunca absoluta)
    private val rutaCsv: Path = Paths.get("src", "main", "resources", "data", "instrumentos", "tiendas.csv")

    // Devuelve todos los registros para el listado
    fun listar(): List<Tienda> = repo.findAll()

    // Busca un registro; null si no existe
    fun buscar(id: Int): Tienda? = repo.findById(id)

    // Devuelve un mensaje de error si algún dato no es válido, o null si todo está bien
    fun validar(x: Tienda): String? {
        if (x.nombre.isBlank()) return "Nombre no puede estar vacío."
        if (x.ciudad.isBlank()) return "Ciudad no puede estar vacío."
        if (x.anioApertura < 0) return "Año de apertura no puede ser negativo."
        if (x.email.isBlank()) return "Email no puede estar vacío."
        if (!x.email.contains("@")) return "Email debe ser un email válido."
        if (x.foto.contains("/") || x.foto.contains("\\")) return "En foto escribe solo el nombre del archivo."
        return null
    }

    // id = 0 -> alta nueva; id > 0 -> modificar (el ID no se toca)
    fun guardar(x: Tienda) {
        x.nombre = x.nombre.trim()
        x.ciudad = x.ciudad.trim()
        x.email = x.email.trim()
        x.foto = x.foto.trim()
        if (x.id == 0) repo.insert(x) else repo.update(x)
    }

    // Cuántas filas de las tablas intermedias se borrarían junto a este registro
    fun contarRelaciones(id: Int): Int = repo.contarTiendasInstrumentos(id) + repo.contarTiendasPatrocinadores(id)

    // Borra primero las filas de las intermedias para no dejar huérfanos.
    // @Transactional: o se hacen todos los DELETE o ninguno
    @Transactional
    fun borrar(id: Int): Boolean {
        repo.deleteTiendasInstrumentos(id)
        repo.deleteTiendasPatrocinadores(id)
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
                Tienda(
                    id = fila[0].trim().toInt(),
                    nombre = fila[1].trim(),
                    ciudad = fila[2].trim(),
                    anioApertura = fila[3].trim().toInt(),
                    email = fila[4].trim(),
                    foto = fila[5].trim()
                )
            } catch (e: Exception) {
                throw IllegalStateException("Error en la línea " + (i + 1) + " de tiendas.csv.")
            }
        }
        repo.deleteAllTiendasInstrumentos()
        repo.deleteAllTiendasPatrocinadores()
        repo.deleteAll()
        registros.forEach { repo.insertConId(it) }
        return registros.size
    }
}
