/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.repository

import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinador
import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinadorVista
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL con JdbcClient y parámetros con nombre (:nombre)
@Repository
class FestivalPatrocinadorRepository(private val jdbcClient: JdbcClient) {

    // RowMapper:  convierte cada fila del ResultSet en un objeto Kotlin
    private val mapper = RowMapper<FestivalPatrocinador> { rs, _ ->
        FestivalPatrocinador(
            idFestival = rs.getInt("id_festival"),
            idPatrocinador = rs.getInt("id_patrocinador"),
            importe = rs.getDouble("importe")
        )
    }

    // Convierte cada fila del JOIN en un objeto "Vista" (con los nombres en vez de solo los IDs)
    private val mapperVista = RowMapper<FestivalPatrocinadorVista> { rs, _ ->
        FestivalPatrocinadorVista(
            idFestival = rs.getInt("id_festival"),
            nombreFestival = rs.getString("nombre_festival"),
            idPatrocinador = rs.getInt("id_patrocinador"),
            nombrePatrocinador = rs.getString("nombre_patrocinador"),
            sector = rs.getString("sector"),
            importe = rs.getDouble("importe")
        )
    }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<FestivalPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT fp.id_festival, f.nombre AS nombre_festival,
                   fp.id_patrocinador, p.nombre AS nombre_patrocinador, p.sector,
                   fp.importe
            FROM festivales_patrocinadores fp
            JOIN festivales f ON f.id = fp.id_festival
            JOIN patrocinadores p ON p.id = fp.id_patrocinador
            ORDER BY f.nombre, p.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Igual que el listado pero solo las de un festival (para su detalle)
    fun findVistaByFestival(idFestival: Int): List<FestivalPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT fp.id_festival, f.nombre AS nombre_festival,
                   fp.id_patrocinador, p.nombre AS nombre_patrocinador, p.sector,
                   fp.importe
            FROM festivales_patrocinadores fp
            JOIN festivales f ON f.id = fp.id_festival
            JOIN patrocinadores p ON p.id = fp.id_patrocinador
            WHERE fp.id_festival = :idFestival ORDER BY fp.importe DESC
            """
        )
            .param("idFestival", idFestival)
            .query(mapperVista)
            .list()

    // Solo los patrocinios de un patrocinador (para su detalle)
    fun findVistaByPatrocinador(idPatrocinador: Int): List<FestivalPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT fp.id_festival, f.nombre AS nombre_festival,
                   fp.id_patrocinador, p.nombre AS nombre_patrocinador, p.sector,
                   fp.importe
            FROM festivales_patrocinadores fp
            JOIN festivales f ON f.id = fp.id_festival
            JOIN patrocinadores p ON p.id = fp.id_patrocinador
            WHERE fp.id_patrocinador = :idPatrocinador ORDER BY f.nombre
            """
        )
            .param("idPatrocinador", idPatrocinador)
            .query(mapperVista)
            .list()

    // Busca una fila por su clave; devuelve null si no existe
    fun findById(idFestival: Int, idPatrocinador: Int): FestivalPatrocinador? =
        jdbcClient.sql(
            "SELECT * FROM festivales_patrocinadores WHERE id_festival = :idFestival AND id_patrocinador = :idPatrocinador"
        )
            .param("idFestival", idFestival)
            .param("idPatrocinador", idPatrocinador)
            .query(mapper)
            .optional()
            .orElse(null)

    // Inserta una fila nueva
    fun insert(fp: FestivalPatrocinador): Int =
        jdbcClient.sql(
            """
            INSERT INTO festivales_patrocinadores (id_festival, id_patrocinador, importe)
            VALUES (:idFestival, :idPatrocinador, :importe)
            """
        )
            .param("idFestival", fp.idFestival)
            .param("idPatrocinador", fp.idPatrocinador)
            .param("importe", fp.importe)
            .update()

    // Solo se modifica el atributo propio de la relación, nunca los IDs
    fun updateImporte(fp: FestivalPatrocinador): Int =
        jdbcClient.sql(
            """
            UPDATE festivales_patrocinadores SET importe = :importe
            WHERE id_festival = :idFestival AND id_patrocinador = :idPatrocinador
            """
        )
            .param("importe", fp.importe)
            .param("idFestival", fp.idFestival)
            .param("idPatrocinador", fp.idPatrocinador)
            .update()

    // Borra una relación concreta usando la clave compuesta (los 2 IDs)
    fun delete(idFestival: Int, idPatrocinador: Int): Int =
        jdbcClient.sql(
            "DELETE FROM festivales_patrocinadores WHERE id_festival = :idFestival AND id_patrocinador = :idPatrocinador"
        )
            .param("idFestival", idFestival)
            .param("idPatrocinador", idPatrocinador)
            .update()

    // Para no dejar huérfanos al borrar un festival o un patrocinador
    fun deleteByFestival(idFestival: Int): Int =
        jdbcClient.sql("DELETE FROM festivales_patrocinadores WHERE id_festival = :idFestival")
            .param("idFestival", idFestival)
            .update()

    // Borra todos los patrocinios de un patrocinador (para no dejar huérfanos)
    fun deleteByPatrocinador(idPatrocinador: Int): Int =
        jdbcClient.sql("DELETE FROM festivales_patrocinadores WHERE id_patrocinador = :idPatrocinador")
            .param("idPatrocinador", idPatrocinador)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM festivales_patrocinadores").update()
}
