/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.github.doyaaaaaken.kotlincsv.dsl.csvReader
import com.mozarinhos.proyectoMusica.instrumentos.model.Tienda
import com.mozarinhos.proyectoMusica.instrumentos.repository.TiendaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Files
import java.nio.file.Path

@Service
class TiendaService(private val repository: TiendaRepository) {
    private val ruta = Path.of("src/main/resources/data/instrumentos/tiendas.csv")

    fun listar() = repository.listar()
    fun buscar(id: Int) = repository.buscarPorId(id)
    fun borrar(id: Int) = repository.borrar(id)

    fun guardar(x: Tienda) {
        if (x.id_tienda == 0) repository.crear(x) else repository.actualizar(x)
    }

    @Transactional
    fun importarCsv(): Int {
        val filas = Files.newInputStream(ruta).use { csvReader { delimiter = ';' }.readAll(it) }
        filas.forEach { f -> repository.importar(Tienda(f[0].toInt(), f[1], f[2], f[3].toInt(), f[4], f[5])) }
        return filas.size
    }
}
