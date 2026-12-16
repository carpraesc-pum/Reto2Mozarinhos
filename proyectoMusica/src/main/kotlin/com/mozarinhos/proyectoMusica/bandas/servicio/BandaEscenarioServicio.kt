/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.servicio

import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenario
import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenarioVista
import com.mozarinhos.proyectoMusica.bandas.modelo.OpcionBandaEscenario
import com.mozarinhos.proyectoMusica.bandas.repositorio.BandaEscenarioRepositorio
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia BANDAS_ESCENARIOS: valida y usa el repositorio
@Service
class BandaEscenarioServicio(private val repo: BandaEscenarioRepositorio) {

    fun listar(): List<BandaEscenarioVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<BandaEscenarioVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<BandaEscenarioVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): BandaEscenario? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionBandaEscenario> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionBandaEscenario> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: BandaEscenario): String? {
        if (opcionesIzquierda().none { it.id == x.idBanda }) return "Elige banda de la lista."
        if (opcionesDerecha().none { it.id == x.idEscenario }) return "Elige escenario de la lista."
        if (buscar(x.idBanda, x.idEscenario) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: BandaEscenario): String? {
        if (x.entradas < 0) return "Entradas vendidas debe ser cero o mayor."
        return null
    }

    fun crear(x: BandaEscenario) {

        repo.insert(x)
    }

    fun modificar(x: BandaEscenario): Boolean {

        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
