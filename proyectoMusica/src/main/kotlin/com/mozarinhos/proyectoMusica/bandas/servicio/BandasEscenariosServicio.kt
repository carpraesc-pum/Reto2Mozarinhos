package com.mozarinhos.proyectoMusica.bandas.servicio

import com.mozarinhos.proyectoMusica.bandasEscenarios.modelo.BandaEscenario
import com.mozarinhos.proyectoMusica.bandasEscenarios.repositorio.BandaEscenarioDao

class BandasEscenariosServicio(
    private val dao: BandaEscenarioDao = BandaEscenarioDao()
) {
    fun listarAsignaciones(): List<BandaEscenario> = dao.listarAsignaciones()

    fun mostrarAsignacionesDetalladas() = dao.leerInformacionDetallada()

    fun asignarBanda(idEscenario: Int, idBanda: Int, entradas: Int): Boolean =
        dao.asignarBandaAEscenarioTransaccional(idEscenario, idBanda, entradas)

    fun eliminarAsignacion(idEscenario: Int, idBanda: Int) =
        dao.eliminarAsignacion(idEscenario, idBanda)
}