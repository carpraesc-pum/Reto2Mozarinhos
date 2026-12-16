package com.mozarinhos.proyectoMusica.bandas.servicio

import com.mozarinhos.proyectoMusica.bandas.modelo.Escenarios
import com.mozarinhos.proyectoMusica.bandas.repositorio.EscenarioDao

class EscenariosServicio(
    private val escenarioDao: EscenarioDao = EscenarioDao()
) {
    fun listarEscenarios(): List<Escenarios> = escenarioDao.listarTodos()

    fun mostrarEscenarios() = escenarioDao.leerInformacion()

    fun crearEscenario(nombre: String, aforo: Int) {
        escenarioDao.añadirEscenario(nombre, aforo)
    }

    fun actualizarEscenario(id: Int, nombre: String, aforo: Int) {
        escenarioDao.modificarEscenario(id, nombre, aforo)
    }

    fun eliminarEscenario(id: Int) {
        escenarioDao.eliminarEscenario(id)
    }

    fun existeEscenario(id: Int): Boolean = escenarioDao.existeEscenario(id)
}