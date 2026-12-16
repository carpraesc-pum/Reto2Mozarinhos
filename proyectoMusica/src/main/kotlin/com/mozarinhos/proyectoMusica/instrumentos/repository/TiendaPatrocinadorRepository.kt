
/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.repository

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinadorDetalle
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class TiendaPatrocinadorRepository(private val jdbcClient: JdbcClient) {

    fun listar(): List<TiendaPatrocinadorDetalle> = jdbcClient.sql(
        """
        SELECT tp.id_tienda, tp.id_patrocinador, t.nombre AS tienda,
               p.nombre AS patrocinador, tp.importe
        FROM tiendas_patrocinadores tp
        JOIN tiendas t ON t.id_tienda = tp.id_tienda
        JOIN patrocinadores p ON p.id = tp.id_patrocinador
        ORDER BY t.nombre, p.nombre
        """
    ).query(TiendaPatrocinadorDetalle::class.java).list().filterNotNull()

    fun buscar(idTienda: Int, idPatrocinador: Int): TiendaPatrocinador? = jdbcClient.sql(
        "SELECT * FROM tiendas_patrocinadores WHERE id_tienda = :idTienda AND id_patrocinador = :idPatrocinador"
    )
        .param("idTienda", idTienda)
        .param("idPatrocinador", idPatrocinador)
        .query(TiendaPatrocinador::class.java).optional().orElse(null)

    // Devuelve 0 si la relación ya existía
    fun crear(x: TiendaPatrocinador): Int = jdbcClient.sql(
        """
        INSERT INTO tiendas_patrocinadores (id_tienda, id_patrocinador, importe)
        VALUES (:idTienda, :idPatrocinador, :importe)
        ON CONFLICT DO NOTHING
        """
    )
        .param("idTienda", x.idTienda)
        .param("idPatrocinador", x.idPatrocinador)
        .param("importe", x.importe)
        .update()

    // Solo se modifica el atributo propio, nunca los IDs
    fun actualizar(x: TiendaPatrocinador): Int = jdbcClient.sql(
        """
        UPDATE tiendas_patrocinadores SET importe = :importe
        WHERE id_tienda = :idTienda AND id_patrocinador = :idPatrocinador
        """
    )
        .param("importe", x.importe)
        .param("idTienda", x.idTienda)
        .param("idPatrocinador", x.idPatrocinador)
        .update()

    fun borrar(idTienda: Int, idPatrocinador: Int): Int = jdbcClient.sql(
        "DELETE FROM tiendas_patrocinadores WHERE id_tienda = :idTienda AND id_patrocinador = :idPatrocinador"
    )
        .param("idTienda", idTienda)
        .param("idPatrocinador", idPatrocinador)
        .update()
}


