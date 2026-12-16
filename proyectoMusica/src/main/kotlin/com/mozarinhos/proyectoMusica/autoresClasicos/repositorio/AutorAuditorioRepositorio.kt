/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.repositorio

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorio
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorioVista
import com.mozarinhos.proyectoMusica.autoresClasicos.model.OpcionAutorAuditorio
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia AUDITORIOS_AUTORES_CLASICOS: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class AutorAuditorioRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto AutorAuditorio
    private val mapper = RowMapper<AutorAuditorio> { rs, _ ->
        AutorAuditorio(
            idAutor = rs.getInt("id_autores_clasicos"),
            idAuditorio = rs.getInt("id_auditorios"),
            obraInterpretada = rs.getString("obra_interpretada") ?: ""
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<AutorAuditorioVista> { rs, _ ->
        AutorAuditorioVista(
            idAutor = rs.getInt("id_izq"),
            nombreAutor = rs.getString("nombre_izq") ?: "",
            idAuditorio = rs.getInt("id_der"),
            nombreAuditorio = rs.getString("nombre_der") ?: "",
            obraInterpretada = rs.getString("obra_interpretada") ?: ""
        )
    }

    private val mapperOpcion = RowMapper<OpcionAutorAuditorio> { rs, _ -> OpcionAutorAuditorio(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<AutorAuditorioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_autores_clasicos AS id_izq, a.nombre AS nombre_izq, r.id_auditorios AS id_der, b.nombre AS nombre_der, r.obra_interpretada
            FROM auditorios_autores_clasicos r
            JOIN autores_clasicos a ON a.id = r.id_autores_clasicos
            JOIN auditorios b ON b.id = r.id_auditorios
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Autor (para su detalle)
    fun findVistaByLeft(id: Int): List<AutorAuditorioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_autores_clasicos AS id_izq, a.nombre AS nombre_izq, r.id_auditorios AS id_der, b.nombre AS nombre_der, r.obra_interpretada
            FROM auditorios_autores_clasicos r
            JOIN autores_clasicos a ON a.id = r.id_autores_clasicos
            JOIN auditorios b ON b.id = r.id_auditorios
            WHERE r.id_autores_clasicos = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Auditorio (para su detalle)
    fun findVistaByRight(id: Int): List<AutorAuditorioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_autores_clasicos AS id_izq, a.nombre AS nombre_izq, r.id_auditorios AS id_der, b.nombre AS nombre_der, r.obra_interpretada
            FROM auditorios_autores_clasicos r
            JOIN autores_clasicos a ON a.id = r.id_autores_clasicos
            JOIN auditorios b ON b.id = r.id_auditorios
            WHERE r.id_auditorios = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): AutorAuditorio? =
        jdbcClient.sql("SELECT * FROM auditorios_autores_clasicos WHERE id_autores_clasicos = :idIzq AND id_auditorios = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Autor
    fun opcionesIzquierda(): List<OpcionAutorAuditorio> =
        jdbcClient.sql("SELECT id, nombre FROM autores_clasicos ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Auditorio
    fun opcionesDerecha(): List<OpcionAutorAuditorio> =
        jdbcClient.sql("SELECT id, nombre FROM auditorios ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: AutorAuditorio): Int =
        jdbcClient.sql("INSERT INTO auditorios_autores_clasicos (id_autores_clasicos, id_auditorios, obra_interpretada) VALUES (:idAutor, :idAuditorio, :obraInterpretada)")
            .param("idAutor", x.idAutor)
            .param("idAuditorio", x.idAuditorio)
            .param("obraInterpretada", x.obraInterpretada)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: AutorAuditorio): Int =
        jdbcClient.sql("UPDATE auditorios_autores_clasicos SET obra_interpretada = :obraInterpretada WHERE id_autores_clasicos = :idAutor AND id_auditorios = :idAuditorio")
            .param("obraInterpretada", x.obraInterpretada)
            .param("idAutor", x.idAutor)
            .param("idAuditorio", x.idAuditorio)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM auditorios_autores_clasicos WHERE id_autores_clasicos = :idIzq AND id_auditorios = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
