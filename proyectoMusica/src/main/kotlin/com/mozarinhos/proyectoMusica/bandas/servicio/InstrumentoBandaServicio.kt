/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.servicio

import com.mozarinhos.proyectoMusica.bandas.modelo.InstrumentoBanda
import com.mozarinhos.proyectoMusica.bandas.modelo.InstrumentoBandaVista
import com.mozarinhos.proyectoMusica.bandas.modelo.OpcionInstrumentoBanda
import com.mozarinhos.proyectoMusica.bandas.repositorio.InstrumentoBandaRepositorio
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia INSTRUMENTOS_BANDA: valida y usa el repositorio
@Service
class InstrumentoBandaServicio(private val repo: InstrumentoBandaRepositorio) {

    fun listar(): List<InstrumentoBandaVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<InstrumentoBandaVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<InstrumentoBandaVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): InstrumentoBanda? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionInstrumentoBanda> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionInstrumentoBanda> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: InstrumentoBanda): String? {
        if (opcionesIzquierda().none { it.id == x.idBanda }) return "Elige banda de la lista."
        if (opcionesDerecha().none { it.id == x.idInstrumento }) return "Elige instrumento de la lista."
        if (buscar(x.idBanda, x.idInstrumento) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: InstrumentoBanda): String? {
        if (x.musico.isBlank()) return "Músico no puede estar vacío."
        return null
    }

    fun crear(x: InstrumentoBanda) {
        x.musico = x.musico.trim()
        repo.insert(x)
    }

    fun modificar(x: InstrumentoBanda): Boolean {
        x.musico = x.musico.trim()
        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
