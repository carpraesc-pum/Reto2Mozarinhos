package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandasEscenarios.servicio.BandasEscenariosServicio

class BandasEscenariosControlador(
    private val servicio: BandasEscenariosServicio = BandasEscenariosServicio()
) {
    fun listarDetallado() = servicio.mostrarAsignacionesDetalladas()

    fun asignar(idEscenario: Int, idBanda: Int, entradas: Int): Boolean =
        servicio.asignarBanda(idEscenario, idBanda, entradas)

    fun desasignar(idEscenario: Int, idBanda: Int) =
        servicio.eliminarAsignacion(idEscenario, idBanda)
}