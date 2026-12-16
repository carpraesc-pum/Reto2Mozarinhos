package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.Escenarios
import kotlin.collections.find
import kotlin.collections.toMutableList

class EscenariosRepositorio(
    private val escenarioDao: EscenarioDao = EscenarioDao()
) {
    fun leerTodosEscenarios(): MutableList<Escenarios> = escenarioDao.listarTodos().toMutableList()

    fun buscarPorId(id: Int): Escenarios? = escenarioDao.listarTodos().find { it.id == id }

    fun guardarEscenario(escenario: Escenarios) {
        if (escenario.id > 0 && escenarioDao.existeEscenario(escenario.id)) {
            escenarioDao.modificarEscenario(escenario.id, escenario.nombre, escenario.aforoDisponible)
        } else {
            escenarioDao.añadirEscenario(escenario.nombre, escenario.aforoDisponible)
        }
    }

    fun borrarPorId(id: Int) {
        escenarioDao.eliminarEscenario(id)
    }

    fun existe(id: Int): Boolean = escenarioDao.existeEscenario(id)
}