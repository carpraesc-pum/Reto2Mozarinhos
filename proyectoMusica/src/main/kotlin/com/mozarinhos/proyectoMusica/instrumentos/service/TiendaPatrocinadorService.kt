package com.mozarinhos.proyectoMusica.instrumentos.service

/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.repository.TiendaPatrocinadorRepository
import org.springframework.stereotype.Service

@Service
class TiendaPatrocinadorService(private val repository: TiendaPatrocinadorRepository) {
    fun listar() = repository.listar()
    fun buscar(idTienda: Int, idPatrocinador: Int) = repository.buscar(idTienda, idPatrocinador)
    fun crear(x: TiendaPatrocinador) = repository.crear(x) == 1
    fun actualizar(x: TiendaPatrocinador) = repository.actualizar(x) == 1
    fun borrar(idTienda: Int, idPatrocinador: Int) = repository.borrar(idTienda, idPatrocinador) == 1
}
