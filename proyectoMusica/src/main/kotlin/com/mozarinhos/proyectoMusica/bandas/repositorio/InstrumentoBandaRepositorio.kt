/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.InstrumentoBanda
import com.mozarinhos.proyectoMusica.bandas.modelo.InstrumentoBandaVista
import com.mozarinhos.proyectoMusica.bandas.modelo.OpcionInstrumentoBanda
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia INSTRUMENTOS_BANDA: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class InstrumentoBandaRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto InstrumentoBanda
    private val mapper = RowMapper<InstrumentoBanda> { rs, _ ->
        InstrumentoBanda(
            idBanda = rs.getInt("id_banda"),
            idInstrumento = rs.getInt("id_instrumentos"),
            musico = rs.getString("musico") ?: ""
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<InstrumentoBandaVista> { rs, _ ->
        InstrumentoBandaVista(
            idBanda = rs.getInt("id_izq"),
            nombreBanda = rs.getString("nombre_izq") ?: "",
            idInstrumento = rs.getInt("id_der"),
            nombreInstrumento = rs.getString("nombre_der") ?: "",
            musico = rs.getString("musico") ?: ""
        )
    }

    private val mapperOpcion = RowMapper<OpcionInstrumentoBanda> { rs, _ -> OpcionInstrumentoBanda(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<InstrumentoBandaVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_instrumentos AS id_der, b.nombre AS nombre_der, r.musico
            FROM instrumentos_banda r
            JOIN bandas a ON a.id = r.id_banda
            JOIN instrumentos b ON b.id = r.id_instrumentos
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Banda (para su detalle)
    fun findVistaByLeft(id: Int): List<InstrumentoBandaVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_instrumentos AS id_der, b.nombre AS nombre_der, r.musico
            FROM instrumentos_banda r
            JOIN bandas a ON a.id = r.id_banda
            JOIN instrumentos b ON b.id = r.id_instrumentos
            WHERE r.id_banda = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Instrumento (para su detalle)
    fun findVistaByRight(id: Int): List<InstrumentoBandaVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_instrumentos AS id_der, b.nombre AS nombre_der, r.musico
            FROM instrumentos_banda r
            JOIN bandas a ON a.id = r.id_banda
            JOIN instrumentos b ON b.id = r.id_instrumentos
            WHERE r.id_instrumentos = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): InstrumentoBanda? =
        jdbcClient.sql("SELECT * FROM instrumentos_banda WHERE id_banda = :idIzq AND id_instrumentos = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Banda
    fun opcionesIzquierda(): List<OpcionInstrumentoBanda> =
        jdbcClient.sql("SELECT id, nombre FROM bandas ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Instrumento
    fun opcionesDerecha(): List<OpcionInstrumentoBanda> =
        jdbcClient.sql("SELECT id, nombre FROM instrumentos ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: InstrumentoBanda): Int =
        jdbcClient.sql("INSERT INTO instrumentos_banda (id_banda, id_instrumentos, musico) VALUES (:idBanda, :idInstrumento, :musico)")
            .param("idBanda", x.idBanda)
            .param("idInstrumento", x.idInstrumento)
            .param("musico", x.musico)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: InstrumentoBanda): Int =
        jdbcClient.sql("UPDATE instrumentos_banda SET musico = :musico WHERE id_banda = :idBanda AND id_instrumentos = :idInstrumento")
            .param("musico", x.musico)
            .param("idBanda", x.idBanda)
            .param("idInstrumento", x.idInstrumento)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM instrumentos_banda WHERE id_banda = :idIzq AND id_instrumentos = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
