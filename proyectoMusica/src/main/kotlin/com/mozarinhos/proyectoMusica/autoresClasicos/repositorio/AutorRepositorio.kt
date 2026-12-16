/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.repositorio

import com.mozarinhos.proyectoMusica.autoresClasicos.model.Autor
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class AutorRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Autor
    private val mapper = RowMapper<Autor> { rs, _ ->
        Autor(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            fechaNacimiento = rs.getString("fecha_nacimiento") ?: "",
            obrasFamosas = rs.getString("obras_famosas") ?: "",
            imagen = rs.getString("imagen") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Autor> =
        jdbcClient.sql("SELECT * FROM autores_clasicos ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Autor? =
        jdbcClient.sql("SELECT * FROM autores_clasicos WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Autor): Int =
        jdbcClient.sql("INSERT INTO autores_clasicos (nombre, fecha_nacimiento, obras_famosas, imagen) VALUES (:nombre, :fechaNacimiento, :obrasFamosas, :imagen)")
            .param("nombre", x.nombre)
            .param("fechaNacimiento", x.fechaNacimiento)
            .param("obrasFamosas", x.obrasFamosas)
            .param("imagen", x.imagen)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Autor): Int =
        jdbcClient.sql("INSERT INTO autores_clasicos (id, nombre, fecha_nacimiento, obras_famosas, imagen) VALUES (:id, :nombre, :fechaNacimiento, :obrasFamosas, :imagen)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("fechaNacimiento", x.fechaNacimiento)
            .param("obrasFamosas", x.obrasFamosas)
            .param("imagen", x.imagen)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Autor): Int =
        jdbcClient.sql("UPDATE autores_clasicos SET nombre = :nombre, fecha_nacimiento = :fechaNacimiento, obras_famosas = :obrasFamosas, imagen = :imagen WHERE id = :id")
            .param("nombre", x.nombre)
            .param("fechaNacimiento", x.fechaNacimiento)
            .param("obrasFamosas", x.obrasFamosas)
            .param("imagen", x.imagen)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM autores_clasicos WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM autores_clasicos").update()

    // Integridad: borra las filas de AUDITORIOS_AUTORES_CLASICOS que apuntan a este registro
    fun deleteAuditoriosAutoresClasicos(id: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_autores_clasicos WHERE id_autores_clasicos = :id")
            .param("id", id)
            .update()

    fun deleteAllAuditoriosAutoresClasicos(): Int =
        jdbcClient.sql("DELETE FROM auditorios_autores_clasicos").update()

    fun contarAuditoriosAutoresClasicos(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM auditorios_autores_clasicos WHERE id_autores_clasicos = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
