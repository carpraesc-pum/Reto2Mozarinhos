/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenario
import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenarioVista
import com.mozarinhos.proyectoMusica.bandas.modelo.OpcionBandaEscenario
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia BANDAS_ESCENARIOS: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class BandaEscenarioRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto BandaEscenario
    private val mapper = RowMapper<BandaEscenario> { rs, _ ->
        BandaEscenario(
            idBanda = rs.getInt("id_banda"),
            idEscenario = rs.getInt("id_escenario"),
            entradas = rs.getInt("entradas")
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<BandaEscenarioVista> { rs, _ ->
        BandaEscenarioVista(
            idBanda = rs.getInt("id_izq"),
            nombreBanda = rs.getString("nombre_izq") ?: "",
            idEscenario = rs.getInt("id_der"),
            nombreEscenario = rs.getString("nombre_der") ?: "",
            entradas = rs.getInt("entradas")
        )
    }

    private val mapperOpcion = RowMapper<OpcionBandaEscenario> { rs, _ -> OpcionBandaEscenario(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<BandaEscenarioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_escenario AS id_der, b.nombre AS nombre_der, r.entradas
            FROM bandas_escenarios r
            JOIN bandas a ON a.id = r.id_banda
            JOIN escenarios b ON b.id = r.id_escenario
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Banda (para su detalle)
    fun findVistaByLeft(id: Int): List<BandaEscenarioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_escenario AS id_der, b.nombre AS nombre_der, r.entradas
            FROM bandas_escenarios r
            JOIN bandas a ON a.id = r.id_banda
            JOIN escenarios b ON b.id = r.id_escenario
            WHERE r.id_banda = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Escenario (para su detalle)
    fun findVistaByRight(id: Int): List<BandaEscenarioVista> =
        jdbcClient.sql(
            """
            SELECT r.id_banda AS id_izq, a.nombre AS nombre_izq, r.id_escenario AS id_der, b.nombre AS nombre_der, r.entradas
            FROM bandas_escenarios r
            JOIN bandas a ON a.id = r.id_banda
            JOIN escenarios b ON b.id = r.id_escenario
            WHERE r.id_escenario = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): BandaEscenario? =
        jdbcClient.sql("SELECT * FROM bandas_escenarios WHERE id_banda = :idIzq AND id_escenario = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Banda
    fun opcionesIzquierda(): List<OpcionBandaEscenario> =
        jdbcClient.sql("SELECT id, nombre FROM bandas ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Escenario
    fun opcionesDerecha(): List<OpcionBandaEscenario> =
        jdbcClient.sql("SELECT id, nombre FROM escenarios ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: BandaEscenario): Int =
        jdbcClient.sql("INSERT INTO bandas_escenarios (id_banda, id_escenario, entradas) VALUES (:idBanda, :idEscenario, :entradas)")
            .param("idBanda", x.idBanda)
            .param("idEscenario", x.idEscenario)
            .param("entradas", x.entradas)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: BandaEscenario): Int =
        jdbcClient.sql("UPDATE bandas_escenarios SET entradas = :entradas WHERE id_banda = :idBanda AND id_escenario = :idEscenario")
            .param("entradas", x.entradas)
            .param("idBanda", x.idBanda)
            .param("idEscenario", x.idEscenario)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM bandas_escenarios WHERE id_banda = :idIzq AND id_escenario = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
