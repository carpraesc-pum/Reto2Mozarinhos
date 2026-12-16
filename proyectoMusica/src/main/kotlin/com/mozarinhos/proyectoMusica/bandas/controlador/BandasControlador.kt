/**
 * @author Fabio Zamudio Grimaldo
 * Entidad: BandasControlador
 */

package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandas.servicio.BandasServicio

class BandasControlador(
    private val servicio: BandasServicio = BandasServicio()
) {
    fun listar() = servicio.mostrarBandas()

    fun registrar(nombre: String, genero: String, anio: Int, ventas: Double?) {
        servicio.crearBanda(nombre, genero, anio, ventas)
    }

    fun editar(id: Int, nombre: String, genero: String, anio: Int, ventas: Double?) {
        servicio.actualizarBanda(id, nombre, genero, anio, ventas)
    }

    fun eliminar(id: Int) {
        servicio.eliminarBanda(id)
    }
}