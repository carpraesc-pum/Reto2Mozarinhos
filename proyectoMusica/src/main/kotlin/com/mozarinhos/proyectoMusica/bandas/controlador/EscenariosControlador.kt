package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.escenarios.servicio.EscenariosServicio

class EscenariosControlador(
    private val servicio: EscenariosServicio = EscenariosServicio()
) {
    fun listar() = servicio.mostrarEscenarios()

    fun registrar(nombre: String, aforo: Int) {
        servicio.crearEscenario(nombre, aforo)
    }

    fun editar(id: Int, nombre: String, aforo: Int) {
        servicio.actualizarEscenario(id, nombre, aforo)
    }

    fun eliminar(id: Int) {
        servicio.eliminarEscenario(id)
    }

    fun existe(id: Int): Boolean = servicio.existeEscenario(id)
}