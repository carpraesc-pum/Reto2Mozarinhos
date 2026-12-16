/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class InstrumentoRepository(private val jdbcClient: JdbcClient) {

    fun listar(): List<Instrumento> = jdbcClient.sql("SELECT * FROM instrumentos")
        .query(Instrumento::class.java).list().filterNotNull()

    fun buscarPorId(id: Int): Instrumento? = jdbcClient.sql("SELECT * FROM instrumentos WHERE id_instrumento = :id")
        .param("id", id).query(Instrumento::class.java).optional().orElse(null)

    fun crear(x: Instrumento): Int =
        jdbcClient.sql("INSERT INTO instrumentos (nombre, familia, anio, peso_kg, imagen) VALUES (:nombre, :familia, :anio, :peso_kg, :imagen)")
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso_kg", x.pesoKg)
            .param("imagen", x.foto)
            .update()

    fun actualizar(x: Instrumento): Int =
        jdbcClient.sql("UPDATE instrumentos SET nombre = :nombre, familia = :familia, anio = :anio, peso_kg = :peso_kg, imagen = :imagen WHERE id_instrumento = :id")
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso_kg", x.pesoKg)
            .param("imagen", x.foto)
            .param("id", x.id_instrumento)
            .update()

    // Inserta o actualiza por ID: reimportar no deja registros huérfanos
    fun importar(x: Instrumento): Int =
        jdbcClient.sql("""INSERT INTO instrumentos (id_instrumento, nombre, familia, anio, peso_kg, imagen) VALUES (:id, :nombre, :familia, :anio, :peso_kg, :imagen)
            ON CONFLICT(id_instrumento) DO UPDATE SET nombre = :nombre, familia = :familia, anio = :anio, peso_kg = :peso_kg, imagen = :imagen""")
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso_kg", x.pesoKg)
            .param("imagen", x.foto)
            .param("id", x.id_instrumento)
            .update()

    fun borrar(id: Int): Int =
        jdbcClient.sql("DELETE FROM instrumentos WHERE id_instrumento = :id").param("id", id).update()
}
