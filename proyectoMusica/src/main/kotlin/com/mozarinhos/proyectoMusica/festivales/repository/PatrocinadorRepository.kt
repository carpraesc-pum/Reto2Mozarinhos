/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.repository

import com.mozarinhos.proyectoMusica.festivales.model.Patrocinador
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL con JdbcClient y parámetros con nombre (:nombre)
@Repository
class PatrocinadorRepository(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Kotlin
    private val mapper = RowMapper<Patrocinador> { rs, _ ->
        Patrocinador(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre"),
            sector = rs.getString("sector") ?: "",
            pais = rs.getString("pais") ?: "",
            aportacionAnual = rs.getDouble("aportacionAnual"),
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Patrocinador> =
        jdbcClient.sql("SELECT * FROM Patrocinador ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su clave; devuelve null si no existe
    fun findById(id: Int): Patrocinador? =
        jdbcClient.sql("SELECT * FROM Patrocinador WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Inserta una fila nueva
    fun insert(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            INSERT INTO Patrocinador (nombre, sector, pais, aportacionAnual, foto)
            VALUES (:nombre, :sector, :pais, :aportacionAnual, :foto)
            """
        )
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .update()

    // Inserta respetando el ID que viene del CSV
    fun insertConId(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            INSERT INTO Patrocinador (id, nombre, sector, pais, aportacionAnual, foto)
            VALUES (:id, :nombre, :sector, :pais, :aportacionAnual, :foto)
            """
        )
            .param("id", p.id)
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .update()

    // Modifica todos los campos menos el ID
    fun update(p: Patrocinador): Int =
        jdbcClient.sql(
            """
            UPDATE Patrocinador
            SET nombre = :nombre, sector = :sector, pais = :pais, aportacionAnual = :aportacionAnual, foto = :foto
            WHERE id = :id
            """
        )
            .param("nombre", p.nombre)
            .param("sector", p.sector)
            .param("pais", p.pais)
            .param("aportacionAnual", p.aportacionAnual)
            .param("foto", p.foto)
            .param("id", p.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM Patrocinador WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM Patrocinador").update()

    // Tabla TIENDAS_PATROCINADORES (relación de Lucía): se limpia aquí para que
    // al borrar un patrocinador no queden filas apuntando a un patrocinador que ya no existe
    fun deleteTiendasDePatrocinador(idPatrocinador: Int): Int =
        jdbcClient.sql("DELETE FROM tiendas_patrocinadores WHERE id_patrocinador = :idPatrocinador")
            .param("idPatrocinador", idPatrocinador)
            .update()

    fun deleteAllTiendasPatrocinadores(): Int =
        jdbcClient.sql("DELETE FROM tiendas_patrocinadores").update()

    fun contarTiendasDePatrocinador(idPatrocinador: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM tiendas_patrocinadores WHERE id_patrocinador = :idPatrocinador")
            .param("idPatrocinador", idPatrocinador)
            .query(Int::class.javaObjectType)
            .single()
}
