/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class InstrumentoRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Instrumento
    private val mapper = RowMapper<Instrumento> { rs, _ ->
        Instrumento(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            familia = rs.getString("familia") ?: "",
            anio = rs.getInt("anio"),
            peso = rs.getDouble("peso"),
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Instrumento> =
        jdbcClient.sql("SELECT * FROM instrumentos ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Instrumento? =
        jdbcClient.sql("SELECT * FROM instrumentos WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Instrumento): Int =
        jdbcClient.sql("INSERT INTO instrumentos (nombre, familia, anio, peso, foto) VALUES (:nombre, :familia, :anio, :peso, :foto)")
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso", x.peso)
            .param("foto", x.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Instrumento): Int =
        jdbcClient.sql("INSERT INTO instrumentos (id, nombre, familia, anio, peso, foto) VALUES (:id, :nombre, :familia, :anio, :peso, :foto)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso", x.peso)
            .param("foto", x.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Instrumento): Int =
        jdbcClient.sql("UPDATE instrumentos SET nombre = :nombre, familia = :familia, anio = :anio, peso = :peso, foto = :foto WHERE id = :id")
            .param("nombre", x.nombre)
            .param("familia", x.familia)
            .param("anio", x.anio)
            .param("peso", x.peso)
            .param("foto", x.foto)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM instrumentos WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM instrumentos").update()

    // Integridad: borra las filas de TIENDAS_INSTRUMENTOS que apuntan a este registro
    fun deleteTiendasInstrumentos(id: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_instrumentos WHERE id_instrumento = :id")
            .param("id", id)
            .update()

    fun deleteAllTiendasInstrumentos(): Int =
        jdbcClient.sql("DELETE FROM tiendas_instrumentos").update()

    fun contarTiendasInstrumentos(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM tiendas_instrumentos WHERE id_instrumento = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()

    // Integridad: borra las filas de INSTRUMENTOS_BANDA que apuntan a este registro
    fun deleteInstrumentosBanda(id: Int): Int =
        jdbcClient.sql("DELETE FROM instrumentos_banda WHERE id_instrumentos = :id")
            .param("id", id)
            .update()

    fun deleteAllInstrumentosBanda(): Int =
        jdbcClient.sql("DELETE FROM instrumentos_banda").update()

    fun contarInstrumentosBanda(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM instrumentos_banda WHERE id_instrumentos = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
