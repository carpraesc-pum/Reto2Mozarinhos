/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.repository

import com.mozarinhos.proyectoMusica.festivales.model.Patrocinador
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO:  la única capa que habla con la BD. Cada función = una consulta SQL con JdbcClient y parámetros con nombre (:nombre)
@Repository
class PatrocinadorRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Kotlin
    private val mapper = RowMapper<Patrocinador> { rs, _ ->
        Patrocinador(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre"),
            sector = rs.getString("sector"),
            pais = rs.getString("pais"),
            aportacionAnual = rs.getDouble("aportacion_anual"),
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Patrocinador> =
        jdbcClient.sql("SELECT * FROM patrocinadores ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su clave; devuelve null si no existe
    fun findById(id: Int): Patrocinador? =
        jdbcClient.sql("SELECT * FROM patrocinadores WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Inserta una fila nueva
    fun insert(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            INSERT INTO patrocinadores (nombre, sector, pais, aportacion_anual, foto)
            VALUES (:nombre, :sector, :pais, :aportacionAnual, :foto)
            """
        )
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .update()

    // Inserta respetando el ID que viene del CSV
    fun insertConId(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            INSERT INTO patrocinadores (id, nombre, sector, pais, aportacion_anual, foto)
            VALUES (:id, :nombre, :sector, :pais, :aportacionAnual, :foto)
            """
        )
            .param("id", p.id)
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .update()

    // Modifica todos los campos menos el ID
    fun update(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            UPDATE patrocinadores
            SET nombre = :nombre, sector = :sector, pais = :pais, aportacion_anual = :aportacionAnual, foto = :foto
            WHERE id = :id
            """
        )
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .param("id", p.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM patrocinadores WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM patrocinadores").update()
}
