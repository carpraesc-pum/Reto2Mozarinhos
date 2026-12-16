/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaInstrumento
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaInstrumentoVista
import com.mozarinhos.proyectoMusica.instrumentos.model.OpcionTiendaInstrumento
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia TIENDAS_INSTRUMENTOS: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class TiendaInstrumentoRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto TiendaInstrumento
    private val mapper = RowMapper<TiendaInstrumento> { rs, _ ->
        TiendaInstrumento(
            idTienda = rs.getInt("id_tienda"),
            idInstrumento = rs.getInt("id_instrumento"),
            precio = rs.getDouble("precio"),
            stock = rs.getInt("stock")
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<TiendaInstrumentoVista> { rs, _ ->
        TiendaInstrumentoVista(
            idTienda = rs.getInt("id_izq"),
            nombreTienda = rs.getString("nombre_izq") ?: "",
            idInstrumento = rs.getInt("id_der"),
            nombreInstrumento = rs.getString("nombre_der") ?: "",
            precio = rs.getDouble("precio"),
            stock = rs.getInt("stock")
        )
    }

    private val mapperOpcion = RowMapper<OpcionTiendaInstrumento> { rs, _ -> OpcionTiendaInstrumento(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<TiendaInstrumentoVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_instrumento AS id_der, b.nombre AS nombre_der, r.precio, r.stock
            FROM tiendas_instrumentos r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN instrumentos b ON b.id = r.id_instrumento
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Tienda (para su detalle)
    fun findVistaByLeft(id: Int): List<TiendaInstrumentoVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_instrumento AS id_der, b.nombre AS nombre_der, r.precio, r.stock
            FROM tiendas_instrumentos r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN instrumentos b ON b.id = r.id_instrumento
            WHERE r.id_tienda = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Instrumento (para su detalle)
    fun findVistaByRight(id: Int): List<TiendaInstrumentoVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_instrumento AS id_der, b.nombre AS nombre_der, r.precio, r.stock
            FROM tiendas_instrumentos r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN instrumentos b ON b.id = r.id_instrumento
            WHERE r.id_instrumento = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): TiendaInstrumento? =
        jdbcClient.sql("SELECT * FROM tiendas_instrumentos WHERE id_tienda = :idIzq AND id_instrumento = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Tienda
    fun opcionesIzquierda(): List<OpcionTiendaInstrumento> =
        jdbcClient.sql("SELECT id, nombre FROM tiendas ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Instrumento
    fun opcionesDerecha(): List<OpcionTiendaInstrumento> =
        jdbcClient.sql("SELECT id, nombre FROM instrumentos ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: TiendaInstrumento): Int =
        jdbcClient.sql("INSERT INTO tiendas_instrumentos (id_tienda, id_instrumento, precio, stock) VALUES (:idTienda, :idInstrumento, :precio, :stock)")
            .param("idTienda", x.idTienda)
            .param("idInstrumento", x.idInstrumento)
            .param("precio", x.precio)
            .param("stock", x.stock)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: TiendaInstrumento): Int =
        jdbcClient.sql("UPDATE tiendas_instrumentos SET precio = :precio, stock = :stock WHERE id_tienda = :idTienda AND id_instrumento = :idInstrumento")
            .param("precio", x.precio)
            .param("stock", x.stock)
            .param("idTienda", x.idTienda)
            .param("idInstrumento", x.idInstrumento)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_instrumentos WHERE id_tienda = :idIzq AND id_instrumento = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
