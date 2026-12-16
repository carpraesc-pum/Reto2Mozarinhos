/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.repositorio

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestival
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestivalVista
import com.mozarinhos.proyectoMusica.autoresClasicos.model.OpcionAuditorioFestival
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia AUDITORIOS_FESTIVALES: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class AuditorioFestivalRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto AuditorioFestival
    private val mapper = RowMapper<AuditorioFestival> { rs, _ ->
        AuditorioFestival(
            idAuditorio = rs.getInt("id_auditorio"),
            idFestival = rs.getInt("id_festival"),
            conciertos = rs.getInt("conciertos_festival_aditorio")
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<AuditorioFestivalVista> { rs, _ ->
        AuditorioFestivalVista(
            idAuditorio = rs.getInt("id_izq"),
            nombreAuditorio = rs.getString("nombre_izq") ?: "",
            idFestival = rs.getInt("id_der"),
            nombreFestival = rs.getString("nombre_der") ?: "",
            conciertos = rs.getInt("conciertos_festival_aditorio")
        )
    }

    private val mapperOpcion = RowMapper<OpcionAuditorioFestival> { rs, _ -> OpcionAuditorioFestival(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<AuditorioFestivalVista> =
        jdbcClient.sql(
            """
            SELECT r.id_auditorio AS id_izq, a.nombre AS nombre_izq, r.id_festival AS id_der, b.nombre AS nombre_der, r.conciertos_festival_aditorio
            FROM auditorios_festivales r
            JOIN auditorios a ON a.id = r.id_auditorio
            JOIN festivales b ON b.id = r.id_festival
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Auditorio (para su detalle)
    fun findVistaByLeft(id: Int): List<AuditorioFestivalVista> =
        jdbcClient.sql(
            """
            SELECT r.id_auditorio AS id_izq, a.nombre AS nombre_izq, r.id_festival AS id_der, b.nombre AS nombre_der, r.conciertos_festival_aditorio
            FROM auditorios_festivales r
            JOIN auditorios a ON a.id = r.id_auditorio
            JOIN festivales b ON b.id = r.id_festival
            WHERE r.id_auditorio = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Festival (para su detalle)
    fun findVistaByRight(id: Int): List<AuditorioFestivalVista> =
        jdbcClient.sql(
            """
            SELECT r.id_auditorio AS id_izq, a.nombre AS nombre_izq, r.id_festival AS id_der, b.nombre AS nombre_der, r.conciertos_festival_aditorio
            FROM auditorios_festivales r
            JOIN auditorios a ON a.id = r.id_auditorio
            JOIN festivales b ON b.id = r.id_festival
            WHERE r.id_festival = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): AuditorioFestival? =
        jdbcClient.sql("SELECT * FROM auditorios_festivales WHERE id_auditorio = :idIzq AND id_festival = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Auditorio
    fun opcionesIzquierda(): List<OpcionAuditorioFestival> =
        jdbcClient.sql("SELECT id, nombre FROM auditorios ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Festival
    fun opcionesDerecha(): List<OpcionAuditorioFestival> =
        jdbcClient.sql("SELECT id, nombre FROM festivales ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: AuditorioFestival): Int =
        jdbcClient.sql("INSERT INTO auditorios_festivales (id_auditorio, id_festival, conciertos_festival_aditorio) VALUES (:idAuditorio, :idFestival, :conciertos)")
            .param("idAuditorio", x.idAuditorio)
            .param("idFestival", x.idFestival)
            .param("conciertos", x.conciertos)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: AuditorioFestival): Int =
        jdbcClient.sql("UPDATE auditorios_festivales SET conciertos_festival_aditorio = :conciertos WHERE id_auditorio = :idAuditorio AND id_festival = :idFestival")
            .param("conciertos", x.conciertos)
            .param("idAuditorio", x.idAuditorio)
            .param("idFestival", x.idFestival)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_festivales WHERE id_auditorio = :idIzq AND id_festival = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
