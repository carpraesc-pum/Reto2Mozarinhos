/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.Banda
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class BandaRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Banda
    private val mapper = RowMapper<Banda> { rs, _ ->
        Banda(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            genero = rs.getString("genero") ?: "",
            anoFundacion = rs.getInt("ano_fundacion"),
            ventasMillones = rs.getDouble("ventas_millones"),
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Banda> =
        jdbcClient.sql("SELECT * FROM bandas ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Banda? =
        jdbcClient.sql("SELECT * FROM bandas WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Banda): Int =
        jdbcClient.sql("INSERT INTO bandas (nombre, genero, ano_fundacion, ventas_millones, foto) VALUES (:nombre, :genero, :anoFundacion, :ventasMillones, :foto)")
            .param("nombre", x.nombre)
            .param("genero", x.genero)
            .param("anoFundacion", x.anoFundacion)
            .param("ventasMillones", x.ventasMillones)
            .param("foto", x.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Banda): Int =
        jdbcClient.sql("INSERT INTO bandas (id, nombre, genero, ano_fundacion, ventas_millones, foto) VALUES (:id, :nombre, :genero, :anoFundacion, :ventasMillones, :foto)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("genero", x.genero)
            .param("anoFundacion", x.anoFundacion)
            .param("ventasMillones", x.ventasMillones)
            .param("foto", x.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Banda): Int =
        jdbcClient.sql("UPDATE bandas SET nombre = :nombre, genero = :genero, ano_fundacion = :anoFundacion, ventas_millones = :ventasMillones, foto = :foto WHERE id = :id")
            .param("nombre", x.nombre)
            .param("genero", x.genero)
            .param("anoFundacion", x.anoFundacion)
            .param("ventasMillones", x.ventasMillones)
            .param("foto", x.foto)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM bandas WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM bandas").update()

    // Integridad: borra las filas de BANDAS_ESCENARIOS que apuntan a este registro
    fun deleteBandasEscenarios(id: Int): Int =
        jdbcClient.sql("DELETE FROM bandas_escenarios WHERE id_banda = :id")
            .param("id", id)
            .update()

    fun deleteAllBandasEscenarios(): Int =
        jdbcClient.sql("DELETE FROM bandas_escenarios").update()

    fun contarBandasEscenarios(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM bandas_escenarios WHERE id_banda = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()

    // Integridad: borra las filas de INSTRUMENTOS_BANDA que apuntan a este registro
    fun deleteInstrumentosBanda(id: Int): Int =
        jdbcClient.sql("DELETE FROM instrumentos_banda WHERE id_banda = :id")
            .param("id", id)
            .update()

    fun deleteAllInstrumentosBanda(): Int =
        jdbcClient.sql("DELETE FROM instrumentos_banda").update()

    fun contarInstrumentosBanda(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM instrumentos_banda WHERE id_banda = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()

    // Integridad: borra las filas de FESTIVAL_BANDA que apuntan a este registro
    fun deleteFestivalBanda(id: Int): Int =
        jdbcClient.sql("DELETE FROM festival_banda WHERE idBandas = :id")
            .param("id", id)
            .update()

    fun deleteAllFestivalBanda(): Int =
        jdbcClient.sql("DELETE FROM festival_banda").update()

    fun contarFestivalBanda(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM festival_banda WHERE idBandas = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
