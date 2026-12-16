/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.repositorio

import com.mozarinhos.proyectoMusica.autoresClasicos.model.Auditorio
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class AuditorioRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Auditorio
    private val mapper = RowMapper<Auditorio> { rs, _ ->
        Auditorio(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            ciudad = rs.getString("ciudad") ?: "",
            horaConcierto = rs.getString("hora_concierto") ?: "",
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Auditorio> =
        jdbcClient.sql("SELECT * FROM auditorios ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Auditorio? =
        jdbcClient.sql("SELECT * FROM auditorios WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Auditorio): Int =
        jdbcClient.sql("INSERT INTO auditorios (nombre, ciudad, hora_concierto, foto) VALUES (:nombre, :ciudad, :horaConcierto, :foto)")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("horaConcierto", x.horaConcierto)
            .param("foto", x.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Auditorio): Int =
        jdbcClient.sql("INSERT INTO auditorios (id, nombre, ciudad, hora_concierto, foto) VALUES (:id, :nombre, :ciudad, :horaConcierto, :foto)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("horaConcierto", x.horaConcierto)
            .param("foto", x.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Auditorio): Int =
        jdbcClient.sql("UPDATE auditorios SET nombre = :nombre, ciudad = :ciudad, hora_concierto = :horaConcierto, foto = :foto WHERE id = :id")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("horaConcierto", x.horaConcierto)
            .param("foto", x.foto)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM auditorios").update()

    // Integridad: borra las filas de AUDITORIOS_AUTORES_CLASICOS que apuntan a este registro
    fun deleteAuditoriosAutoresClasicos(id: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_autores_clasicos WHERE id_auditorios = :id")
            .param("id", id)
            .update()

    fun deleteAllAuditoriosAutoresClasicos(): Int =
        jdbcClient.sql("DELETE FROM auditorios_autores_clasicos").update()

    fun contarAuditoriosAutoresClasicos(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM auditorios_autores_clasicos WHERE id_auditorios = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()

    // Integridad: borra las filas de AUDITORIOS_FESTIVALES que apuntan a este registro
    fun deleteAuditoriosFestivales(id: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_festivales WHERE id_auditorio = :id")
            .param("id", id)
            .update()

    fun deleteAllAuditoriosFestivales(): Int =
        jdbcClient.sql("DELETE FROM auditorios_festivales").update()

    fun contarAuditoriosFestivales(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM auditorios_festivales WHERE id_auditorio = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
