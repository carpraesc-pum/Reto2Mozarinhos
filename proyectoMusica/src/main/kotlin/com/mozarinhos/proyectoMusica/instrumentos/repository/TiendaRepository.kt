/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.Tienda
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class TiendaRepository(private val jdbcClient: JdbcClient) {

    fun listar(): List<Tienda> = jdbcClient.sql("SELECT * FROM tiendas")
        .query(Tienda::class.java).list().filterNotNull()

    fun buscarPorId(id: Int): Tienda? = jdbcClient.sql("SELECT * FROM tiendas WHERE id_tienda = :id")
        .param("id", id).query(Tienda::class.java).optional().orElse(null)

    fun crear(x: Tienda): Int =
        jdbcClient.sql("INSERT INTO tiendas (nombre, ciudad, anio_apertura, email, foto) VALUES (:nombre, :ciudad, :anio_apertura, :email, :foto)")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anio_apertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .update()

    fun actualizar(x: Tienda): Int =
        jdbcClient.sql("UPDATE tiendas SET nombre = :nombre, ciudad = :ciudad, anio_apertura = :anio_apertura, email = :email, foto = :foto WHERE id_tienda = :id")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anio_apertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .param("id", x.id_tienda)
            .update()

    // Inserta o actualiza por ID: reimportar no deja registros huérfanos
    fun importar(x: Tienda): Int =
        jdbcClient.sql("""INSERT INTO tiendas (id_tienda, nombre, ciudad, anio_apertura, email, foto) VALUES (:id, :nombre, :ciudad, :anio_apertura, :email, :foto)
            ON CONFLICT(id_tienda) DO UPDATE SET nombre = :nombre, ciudad = :ciudad, anio_apertura = :anio_apertura, email = :email, foto = :foto""")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anio_apertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .param("id", x.id_tienda)
            .update()

    fun borrar(id: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas WHERE id_tienda = :id").param("id", id).update()
}
