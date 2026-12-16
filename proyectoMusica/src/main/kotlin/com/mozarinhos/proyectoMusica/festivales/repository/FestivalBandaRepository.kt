/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.repository

import com.mozarinhos.proyectoMusica.festivales.model.BandaOpcion
import com.mozarinhos.proyectoMusica.festivales.model.FestivalBanda
import com.mozarinhos.proyectoMusica.festivales.model.FestivalBandaVista
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL con JdbcClient y parámetros con nombre (:nombre)
@Repository
class FestivalBandaRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Kotlin
    private val mapper = RowMapper<FestivalBanda> { rs, _ ->
        FestivalBanda(
            idFestival = rs.getInt("idFestivales"),
            idBanda = rs.getInt("idBandas"),
            fechaActuacion = rs.getString("fechaActuacion") ?: "",
            cache = rs.getDouble("cache")
        )
    }

    // Convierte cada fila del JOIN en un objeto "Vista" (con los nombres en vez de solo los IDs)
    private val mapperVista = RowMapper<FestivalBandaVista> { rs, _ ->
        FestivalBandaVista(
            idFestival = rs.getInt("id_festival"),
            nombreFestival = rs.getString("nombre_festival"),
            idBanda = rs.getInt("id_banda"),
            nombreBanda = rs.getString("nombre_banda"),
            fechaActuacion = rs.getString("fecha_actuacion") ?: "",
            cache = rs.getDouble("cache")
        )
    }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<FestivalBandaVista> =
        jdbcClient.sql(
            """
            SELECT fb.idFestivales AS id_festival, f.nombre AS nombre_festival,
                   fb.idBandas AS id_banda, b.nombre AS nombre_banda,
                   fb.fechaActuacion AS fecha_actuacion, fb.cache
            FROM festival_banda fb
            JOIN festivales f ON f.id = fb.idFestivales
            JOIN bandas b ON b.id = fb.idBandas
            ORDER BY f.nombre, fb.fechaActuacion
            """
        )
            .query(mapperVista)
            .list()

    // Igual que el listado pero solo las de un festival (para su detalle)
    fun findVistaByFestival(idFestival: Int): List<FestivalBandaVista> =
        jdbcClient.sql(
            """
            SELECT fb.idFestivales AS id_festival, f.nombre AS nombre_festival,
                   fb.idBandas AS id_banda, b.nombre AS nombre_banda,
                   fb.fechaActuacion AS fecha_actuacion, fb.cache
            FROM festival_banda fb
            JOIN festivales f ON f.id = fb.idFestivales
            JOIN bandas b ON b.id = fb.idBandas
            WHERE fb.idFestivales = :idFestival ORDER BY fb.fechaActuacion
            """
        )
            .param("idFestival", idFestival)
            .query(mapperVista)
            .list()

    // Busca una fila por su clave; devuelve null si no existe
    fun findById(idFestival: Int, idBanda: Int): FestivalBanda? =
        jdbcClient.sql("SELECT * FROM festival_banda WHERE idFestivales = :idFestival AND idBandas = :idBanda")
            .param("idFestival", idFestival)
            .param("idBanda", idBanda)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de bandas
    fun findBandas(): List<BandaOpcion> =
        jdbcClient.sql("SELECT id, nombre FROM bandas ORDER BY nombre")
            .query(RowMapper<BandaOpcion> { rs, _ -> BandaOpcion(rs.getInt("id"), rs.getString("nombre")) })
            .list()

    // Comprueba que la banda existe en la tabla de Fabio
    fun existeBanda(idBanda: Int): Boolean =
        jdbcClient.sql("SELECT COUNT(*) FROM bandas WHERE id = :id")
            .param("id", idBanda)
            .query(Int::class.javaObjectType)
            .single() > 0

    // Inserta una fila nueva
    fun insert(fb: FestivalBanda): Int =
        jdbcClient.sql(
            """
            INSERT INTO festival_banda (idFestivales, idBandas, fechaActuacion, cache)
            VALUES (:idFestival, :idBanda, :fechaActuacion, :cache)
            """
        )
            .param("idFestival", fb.idFestival)
            .param("idBanda", fb.idBanda)
            .param("fechaActuacion", fb.fechaActuacion)
            .param("cache", fb.cache)
            .update()

    // Solo se modifican los atributos propios (fecha y caché), nunca los IDs
    fun updateDatos(fb: FestivalBanda): Int =
        jdbcClient.sql(
            """
            UPDATE festival_banda SET fechaActuacion = :fechaActuacion, cache = :cache
            WHERE idFestivales = :idFestival AND idBandas = :idBanda
            """
        )
            .param("fechaActuacion", fb.fechaActuacion)
            .param("cache", fb.cache)
            .param("idFestival", fb.idFestival)
            .param("idBanda", fb.idBanda)
            .update()

    // Borra una relación concreta usando la clave compuesta (los 2 IDs)
    fun delete(idFestival: Int, idBanda: Int): Int =
        jdbcClient.sql("DELETE FROM festival_banda WHERE idFestivales = :idFestival AND idBandas = :idBanda")
            .param("idFestival", idFestival)
            .param("idBanda", idBanda)
            .update()

    // Borra todas las filas de un festival (para no dejar huérfanos)
    fun deleteByFestival(idFestival: Int): Int =
        jdbcClient.sql("DELETE FROM festival_banda WHERE idFestivales = :idFestival")
            .param("idFestival", idFestival)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM festival_banda").update()
}
