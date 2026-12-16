package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.Bandas

class BandasRepositorio(
    private val bandaDao: BandaDao = BandaDao()
) {
    fun leerTodasBandas(): MutableList<Bandas> = bandaDao.listarTodas().toMutableList()

    fun buscarPorId(id: Int): Bandas? = bandaDao.listarTodas().find { it.id == id }

    fun guardarBanda(banda: Bandas) {
        if (banda.id > 0 && buscarPorId(banda.id) != null) {
            bandaDao.modificarRegistro(
                banda.id,
                banda.nombre,
                banda.genero,
                banda.ano_fundacion,
                banda.ventas_millones
            )
        } else {
            bandaDao.añadirRegistro(
                banda.nombre,
                banda.genero,
                banda.ano_fundacion,
                banda.ventas_millones
            )
        }
    }

    fun borrarPorId(id: Int) {
        bandaDao.eliminarRegistro(id)
    }
}