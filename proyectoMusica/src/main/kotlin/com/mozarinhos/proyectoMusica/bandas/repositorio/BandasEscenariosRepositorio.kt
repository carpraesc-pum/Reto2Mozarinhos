package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenario
import kotlin.collections.toMutableList

class BandasEscenariosRepositorio(
    private val dao: BandaEscenarioDao = BandaEscenarioDao()
) {
    fun leerTodas(): MutableList<BandaEscenario> = dao.listarAsignaciones().toMutableList()

    fun existe(idEscenario: Int, idBanda: Int): Boolean = dao.existeAsignacion(idEscenario, idBanda)

    fun asignarTransaccional(idEscenario: Int, idBanda: Int, entradas: Int): Boolean =
        dao.asignarBandaAEscenarioTransaccional(idEscenario, idBanda, entradas)

    fun eliminar(idEscenario: Int, idBanda: Int) = dao.eliminarAsignacion(idEscenario, idBanda)
}