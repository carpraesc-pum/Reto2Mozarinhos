/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.repository

import com.mozarinhos.proyectoMusica.festivales.model.Festival
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL con JdbcClient y parámetros con nombre (:nombre)
@Repository
class FestivalRepository(private val jdbcClient: JdbcClient) {

    // Convierte cada fila de la tabla en un objeto Festival
    private val mapper = RowMapper<Festival> { rs, _ ->
        Festival(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre"),
            ciudad = rs.getString("ciudad"),
            asistentes = rs.getInt("asistentes"),
            precioAbono = rs.getDouble("precioabono"),
            categoria = rs.getString("categoria") ?: "",
            descripcion = rs.getString("descripcion") ?: "",
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Festival> =
        jdbcClient.sql("SELECT * FROM festivales ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su clave; devuelve null si no existe
    fun findById(id: Int): Festival? =
        jdbcClient.sql("SELECT * FROM festivales WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(festival: Festival): Int =
        jdbcClient.sql(
            """
            INSERT INTO festivales (nombre, ciudad, asistentes, precioabono, categoria, descripcion, foto)
            VALUES (:nombre, :ciudad, :asistentes, :precioAbono, :categoria, :descripcion, :foto)
            """
        )
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("asistentes", festival.asistentes)
            .param("precioAbono", festival.precioAbono)
            .param("categoria", festival.categoria)
            .param("descripcion", festival.descripcion)
            .param("foto", festival.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(festival: Festival): Int =
        jdbcClient.sql(
            """
            INSERT INTO festivales (id, nombre, ciudad, asistentes, precioabono, categoria, descripcion, foto)
            VALUES (:id, :nombre, :ciudad, :asistentes, :precioAbono, :categoria, :descripcion, :foto)
            """
        )
            .param("id", festival.id)
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("asistentes", festival.asistentes)
            .param("precioAbono", festival.precioAbono)
            .param("categoria", festival.categoria)
            .param("descripcion", festival.descripcion)
            .param("foto", festival.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(festival: Festival): Int =
        jdbcClient.sql(
            """
            UPDATE festivales
            SET nombre = :nombre, ciudad = :ciudad, asistentes = :asistentes, precioabono = :precioAbono,
                categoria = :categoria, descripcion = :descripcion, foto = :foto
            WHERE id = :id
            """
        )
            .param("nombre", festival.nombre)
            .param("ciudad", festival.ciudad)
            .param("asistentes", festival.asistentes)
            .param("precioAbono", festival.precioAbono)
            .param("categoria", festival.categoria)
            .param("descripcion", festival.descripcion)
            .param("foto", festival.foto)
            .param("id", festival.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM festivales WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM festivales").update()

    // Tabla AUDITORIOS_FESTIVALES (relación de Lucas): se limpia aquí para que
    // al borrar un festival no queden filas apuntando a un festival que ya no existe
    fun deleteAuditoriosDeFestival(idFestival: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_festivales WHERE id_festival = :idFestival")
            .param("idFestival", idFestival)
            .update()

    fun deleteAllAuditoriosFestivales(): Int =
        jdbcClient.sql("DELETE FROM auditorios_festivales").update()

    fun contarAuditoriosDeFestival(idFestival: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM auditorios_festivales WHERE id_festival = :idFestival")
            .param("idFestival", idFestival)
            .query(Int::class.javaObjectType)
            .single()
}
