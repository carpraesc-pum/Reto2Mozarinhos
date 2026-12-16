package com.mozarinhos.proyectoMusica.bandas.servicio

import com.mozarinhos.proyectoMusica.bandas.modelo.Bandas
import com.mozarinhos.proyectoMusica.bandas.repositorio.BandaDao

class BandasServicio(
    private val bandaDao: BandaDao = BandaDao()
) {
    fun listarBandas(): List<Bandas> = bandaDao.listarTodas()

    fun mostrarBandas() = bandaDao.leerInformacion()

    fun crearBanda(nombre: String, genero: String, anio: Int, ventas: Double?) {
        bandaDao.añadirRegistro(nombre, genero, anio, ventas)
    }

    fun actualizarBanda(id: Int, nombre: String, genero: String, anio: Int, ventas: Double?) {
        bandaDao.modificarRegistro(id, nombre, genero, anio, ventas)
    }

    fun eliminarBanda(id: Int) {
        bandaDao.eliminarRegistro(id)
    }
}