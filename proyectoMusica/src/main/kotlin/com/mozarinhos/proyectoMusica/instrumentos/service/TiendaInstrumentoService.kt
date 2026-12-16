/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaInstrumento
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaInstrumentoVista
import com.mozarinhos.proyectoMusica.instrumentos.model.OpcionTiendaInstrumento
import com.mozarinhos.proyectoMusica.instrumentos.repository.TiendaInstrumentoRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia TIENDAS_INSTRUMENTOS: valida y usa el repositorio
@Service
class TiendaInstrumentoService(private val repo: TiendaInstrumentoRepository) {

    fun listar(): List<TiendaInstrumentoVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<TiendaInstrumentoVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<TiendaInstrumentoVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): TiendaInstrumento? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionTiendaInstrumento> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionTiendaInstrumento> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: TiendaInstrumento): String? {
        if (opcionesIzquierda().none { it.id == x.idTienda }) return "Elige tienda de la lista."
        if (opcionesDerecha().none { it.id == x.idInstrumento }) return "Elige instrumento de la lista."
        if (buscar(x.idTienda, x.idInstrumento) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: TiendaInstrumento): String? {
        if (x.precio <= 0) return "Precio (€) debe ser mayor que 0."
        if (x.stock < 0) return "Stock debe ser cero o mayor."
        return null
    }

    fun crear(x: TiendaInstrumento) {

        repo.insert(x)
    }

    fun modificar(x: TiendaInstrumento): Boolean {

        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
