/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import com.mozarinhos.proyectoMusica.instrumentos.repository.InstrumentoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path


@Service
class InstrumentoService(private val repository: InstrumentoRepository) {
    private val ruta = Path.of("src/main/resources/data/instrumentos/instrumentos.csv")

    fun listar() = repository.listar()
    fun buscar(id: Int) = repository.buscarPorId(id)
    fun borrar(id: Int) = repository.borrar(id)

    fun guardar(x: Instrumento) {
        if (x.id_instrumento == 0) repository.crear(x) else repository.actualizar(x)
    }

    @Transactional
    fun importarCsv(): Int {
        val filas = Files.newInputStream(ruta).use { csvReader { delimiter = ';' }.readAll(it) }
        filas.forEach { f -> repository.importar(Instrumento(f[0].toInt(), f[1], f[2], f[3].toInt(), f[4].toDouble(), f[5])) }
        return filas.size
    }
}
