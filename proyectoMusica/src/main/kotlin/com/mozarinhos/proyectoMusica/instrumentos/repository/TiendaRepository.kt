/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.Tienda
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class TiendaRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Tienda
    private val mapper = RowMapper<Tienda> { rs, _ ->
        Tienda(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            ciudad = rs.getString("ciudad") ?: "",
            anioApertura = rs.getInt("anioApertura"),
            email = rs.getString("email") ?: "",
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Tienda> =
        jdbcClient.sql("SELECT * FROM tiendas ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Tienda? =
        jdbcClient.sql("SELECT * FROM tiendas WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Tienda): Int =
        jdbcClient.sql("INSERT INTO tiendas (nombre, ciudad, anioApertura, email, foto) VALUES (:nombre, :ciudad, :anioApertura, :email, :foto)")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anioApertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Tienda): Int =
        jdbcClient.sql("INSERT INTO tiendas (id, nombre, ciudad, anioApertura, email, foto) VALUES (:id, :nombre, :ciudad, :anioApertura, :email, :foto)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anioApertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Tienda): Int =
        jdbcClient.sql("UPDATE tiendas SET nombre = :nombre, ciudad = :ciudad, anioApertura = :anioApertura, email = :email, foto = :foto WHERE id = :id")
            .param("nombre", x.nombre)
            .param("ciudad", x.ciudad)
            .param("anioApertura", x.anioApertura)
            .param("email", x.email)
            .param("foto", x.foto)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM tiendas").update()

    // Integridad: borra las filas de TIENDAS_INSTRUMENTOS que apuntan a este registro
    fun deleteTiendasInstrumentos(id: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_instrumentos WHERE id_tienda = :id")
            .param("id", id)
            .update()

    fun deleteAllTiendasInstrumentos(): Int =
        jdbcClient.sql("DELETE FROM tiendas_instrumentos").update()

    fun contarTiendasInstrumentos(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM tiendas_instrumentos WHERE id_tienda = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()

    // Integridad: borra las filas de TIENDAS_PATROCINADORES que apuntan a este registro
    fun deleteTiendasPatrocinadores(id: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_patrocinadores WHERE id_tienda = :id")
            .param("id", id)
            .update()

    fun deleteAllTiendasPatrocinadores(): Int =
        jdbcClient.sql("DELETE FROM tiendas_patrocinadores").update()

    fun contarTiendasPatrocinadores(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM tiendas_patrocinadores WHERE id_tienda = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
