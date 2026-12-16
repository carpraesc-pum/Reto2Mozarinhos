/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinadorVista
import com.mozarinhos.proyectoMusica.instrumentos.model.OpcionTiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.repository.TiendaPatrocinadorRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia TIENDAS_PATROCINADORES: valida y usa el repositorio
@Service
class TiendaPatrocinadorService(private val repo: TiendaPatrocinadorRepository) {

    fun listar(): List<TiendaPatrocinadorVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<TiendaPatrocinadorVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<TiendaPatrocinadorVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): TiendaPatrocinador? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionTiendaPatrocinador> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionTiendaPatrocinador> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: TiendaPatrocinador): String? {
        if (opcionesIzquierda().none { it.id == x.idTienda }) return "Elige tienda de la lista."
        if (opcionesDerecha().none { it.id == x.idPatrocinador }) return "Elige patrocinador de la lista."
        if (buscar(x.idTienda, x.idPatrocinador) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: TiendaPatrocinador): String? {
        if (x.importe <= 0) return "Importe (€) debe ser mayor que 0."
        return null
    }

    fun crear(x: TiendaPatrocinador) {

        repo.insert(x)
    }

    fun modificar(x: TiendaPatrocinador): Boolean {

        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
