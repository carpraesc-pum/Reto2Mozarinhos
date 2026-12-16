/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.servicio

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.bandas.modelo.Banda
import com.mozarinhos.proyectoMusica.bandas.repositorio.BandaRepositorio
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
class BandaServicio(private val repo: BandaRepositorio) {

    // Ruta relativa a src/main/resources/data/ (nunca absoluta)
    private val rutaCsv: Path = Paths.get("src", "main", "resources", "data", "bandas", "bandas.csv")

    // Devuelve todos los registros para el listado
    fun listar(): List<Banda> = repo.findAll()

    // Busca un registro; null si no existe
    fun buscar(id: Int): Banda? = repo.findById(id)

    // Devuelve un mensaje de error si algún dato no es válido, o null si todo está bien
    fun validar(x: Banda): String? {
        if (x.nombre.isBlank()) return "Nombre no puede estar vacío."
        if (x.genero.isBlank()) return "Género no puede estar vacío."
        if (x.anoFundacion < 0) return "Año de fundación no puede ser negativo."
        if (x.ventasMillones < 0) return "Ventas (millones) no puede ser negativo."
        if (x.foto.contains("/") || x.foto.contains("\\")) return "En foto escribe solo el nombre del archivo."
        return null
    }

    // id = 0 -> alta nueva; id > 0 -> modificar (el ID no se toca)
    fun guardar(x: Banda) {
        x.nombre = x.nombre.trim()
        x.genero = x.genero.trim()
        x.foto = x.foto.trim()
        if (x.id == 0) repo.insert(x) else repo.update(x)
    }

    // Cuántas filas de las tablas intermedias se borrarían junto a este registro
    fun contarRelaciones(id: Int): Int = repo.contarBandasEscenarios(id) + repo.contarInstrumentosBanda(id) + repo.contarFestivalBanda(id)

    // Borra primero las filas de las intermedias para no dejar huérfanos.
    // @Transactional: o se hacen todos los DELETE o ninguno
    @Transactional
    fun borrar(id: Int): Boolean {
        repo.deleteBandasEscenarios(id)
        repo.deleteInstrumentosBanda(id)
        repo.deleteFestivalBanda(id)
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
                Banda(
                    id = fila[0].trim().toInt(),
                    nombre = fila[1].trim(),
                    genero = fila[2].trim(),
                    anoFundacion = fila[3].trim().toInt(),
                    ventasMillones = fila[4].trim().toDouble(),
                    foto = fila[5].trim()
                )
            } catch (e: Exception) {
                throw IllegalStateException("Error en la línea " + (i + 1) + " de bandas.csv.")
            }
        }
        repo.deleteAllBandasEscenarios()
        repo.deleteAllInstrumentosBanda()
        repo.deleteAllFestivalBanda()
        repo.deleteAll()
        registros.forEach { repo.insertConId(it) }
        return registros.size
    }
}
