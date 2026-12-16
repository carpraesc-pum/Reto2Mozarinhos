/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinadorVista
import com.mozarinhos.proyectoMusica.instrumentos.model.OpcionTiendaPatrocinador
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO de la intermedia TIENDAS_PATROCINADORES: consultas SQL con JdbcClient y parámetros con nombre
@Repository
class TiendaPatrocinadorRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila en un objeto TiendaPatrocinador
    private val mapper = RowMapper<TiendaPatrocinador> { rs, _ ->
        TiendaPatrocinador(
            idTienda = rs.getInt("id_tienda"),
            idPatrocinador = rs.getInt("id_patrocinador"),
            importe = rs.getDouble("importe")
        )
    }

    // Convierte cada fila del JOIN en un objeto Vista (con nombres en vez de solo IDs)
    private val mapperVista = RowMapper<TiendaPatrocinadorVista> { rs, _ ->
        TiendaPatrocinadorVista(
            idTienda = rs.getInt("id_izq"),
            nombreTienda = rs.getString("nombre_izq") ?: "",
            idPatrocinador = rs.getInt("id_der"),
            nombrePatrocinador = rs.getString("nombre_der") ?: "",
            importe = rs.getDouble("importe")
        )
    }

    private val mapperOpcion = RowMapper<OpcionTiendaPatrocinador> { rs, _ -> OpcionTiendaPatrocinador(rs.getInt("id"), rs.getString("nombre") ?: "") }

    // Listado legible: JOIN para sacar los nombres reales
    fun findAllVista(): List<TiendaPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_patrocinador AS id_der, b.nombre AS nombre_der, r.importe
            FROM tiendas_patrocinadores r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN Patrocinador b ON b.id = r.id_patrocinador
            ORDER BY a.nombre, b.nombre
            """
        )
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Tienda (para su detalle)
    fun findVistaByLeft(id: Int): List<TiendaPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_patrocinador AS id_der, b.nombre AS nombre_der, r.importe
            FROM tiendas_patrocinadores r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN Patrocinador b ON b.id = r.id_patrocinador
            WHERE r.id_tienda = :id
            ORDER BY b.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Solo las filas de un registro de Patrocinador (para su detalle)
    fun findVistaByRight(id: Int): List<TiendaPatrocinadorVista> =
        jdbcClient.sql(
            """
            SELECT r.id_tienda AS id_izq, a.nombre AS nombre_izq, r.id_patrocinador AS id_der, b.nombre AS nombre_der, r.importe
            FROM tiendas_patrocinadores r
            JOIN tiendas a ON a.id = r.id_tienda
            JOIN Patrocinador b ON b.id = r.id_patrocinador
            WHERE r.id_patrocinador = :id
            ORDER BY a.nombre
            """
        )
            .param("id", id)
            .query(mapperVista)
            .list()

    // Busca una relación concreta por la clave compuesta; null si no existe
    fun findById(idIzq: Int, idDer: Int): TiendaPatrocinador? =
        jdbcClient.sql("SELECT * FROM tiendas_patrocinadores WHERE id_tienda = :idIzq AND id_patrocinador = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .query(mapper)
            .optional()
            .orElse(null)

    // Opciones del <select> de Tienda
    fun opcionesIzquierda(): List<OpcionTiendaPatrocinador> =
        jdbcClient.sql("SELECT id, nombre FROM tiendas ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Opciones del <select> de Patrocinador
    fun opcionesDerecha(): List<OpcionTiendaPatrocinador> =
        jdbcClient.sql("SELECT id, nombre FROM Patrocinador ORDER BY nombre")
            .query(mapperOpcion)
            .list()

    // Inserta la relación nueva
    fun insert(x: TiendaPatrocinador): Int =
        jdbcClient.sql("INSERT INTO tiendas_patrocinadores (id_tienda, id_patrocinador, importe) VALUES (:idTienda, :idPatrocinador, :importe)")
            .param("idTienda", x.idTienda)
            .param("idPatrocinador", x.idPatrocinador)
            .param("importe", x.importe)
            .update()

    // Solo se modifican los atributos propios, nunca los IDs
    fun update(x: TiendaPatrocinador): Int =
        jdbcClient.sql("UPDATE tiendas_patrocinadores SET importe = :importe WHERE id_tienda = :idTienda AND id_patrocinador = :idPatrocinador")
            .param("importe", x.importe)
            .param("idTienda", x.idTienda)
            .param("idPatrocinador", x.idPatrocinador)
            .update()

    // Borra una relación concreta (clave compuesta)
    fun delete(idIzq: Int, idDer: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_patrocinadores WHERE id_tienda = :idIzq AND id_patrocinador = :idDer")
            .param("idIzq", idIzq)
            .param("idDer", idDer)
            .update()
}
