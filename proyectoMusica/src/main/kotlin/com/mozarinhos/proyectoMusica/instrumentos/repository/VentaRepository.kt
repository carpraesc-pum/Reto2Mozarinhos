/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.*
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class VentaRepository(private val jdbcClient: JdbcClient) {

    fun listar(): List<VentaDetalle> = jdbcClient.sql("""
        SELECT v.id_instrumento, v.id_tienda, i.nombre AS instrumento, i.familia,
               t.nombre AS tienda, t.ciudad, v.cantidad
        FROM ventas v
        JOIN instrumentos i ON i.id_instrumento = v.id_instrumento
        JOIN tiendas t ON t.id_tienda = v.id_tienda
        ORDER BY t.nombre, i.nombre""")
        .query(VentaDetalle::class.java).list().filterNotNull()

    fun buscar(i: Int, t: Int): Venta? =
        jdbcClient.sql("SELECT * FROM ventas WHERE id_instrumento = :i AND id_tienda = :t")
            .param("i", i).param("t", t).query(Venta::class.java).optional().orElse(null)

    fun crear(v: Venta): Int =
        jdbcClient.sql("INSERT INTO ventas VALUES (:i, :t, :c) ON CONFLICT DO NOTHING")
            .param("i", v.idInstrumento).param("t", v.idTienda).param("c", v.cantidad).update()

    fun actualizar(v: Venta): Int =
        jdbcClient.sql("UPDATE ventas SET cantidad = :c WHERE id_instrumento = :i AND id_tienda = :t")
            .param("i", v.idInstrumento).param("t", v.idTienda).param("c", v.cantidad).update()

    fun borrar(i: Int, t: Int): Int =
        jdbcClient.sql("DELETE FROM ventas WHERE id_instrumento = :i AND id_tienda = :t")
            .param("i", i).param("t", t).update()
}
