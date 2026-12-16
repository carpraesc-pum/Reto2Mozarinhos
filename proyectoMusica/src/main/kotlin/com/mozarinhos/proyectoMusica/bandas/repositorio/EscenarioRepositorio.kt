/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.Escenario
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

// REPOSITORIO: la única capa que habla con la BD. Cada función = una consulta SQL
// con JdbcClient y parámetros con nombre (:nombre), sin concatenar variables.
@Repository
class EscenarioRepositorio(private val jdbcClient: JdbcClient) {

    // RowMapper: convierte cada fila del ResultSet en un objeto Escenario
    private val mapper = RowMapper<Escenario> { rs, _ ->
        Escenario(
            id = rs.getInt("id"),
            nombre = rs.getString("nombre") ?: "",
            aforoDisponible = rs.getInt("aforo_disponible"),
            precioAlquiler = rs.getDouble("precio_alquiler"),
            foto = rs.getString("foto") ?: ""
        )
    }

    // Devuelve todas las filas de la tabla
    fun findAll(): List<Escenario> =
        jdbcClient.sql("SELECT * FROM escenarios ORDER BY id")
            .query(mapper)
            .list()

    // Busca una fila por su ID; null si no existe
    fun findById(id: Int): Escenario? =
        jdbcClient.sql("SELECT * FROM escenarios WHERE id = :id")
            .param("id", id)
            .query(mapper)
            .optional()
            .orElse(null)

    // Alta desde el formulario: el ID lo pone SQLite (autoincremental)
    fun insert(x: Escenario): Int =
        jdbcClient.sql("INSERT INTO escenarios (nombre, aforo_disponible, precio_alquiler, foto) VALUES (:nombre, :aforoDisponible, :precioAlquiler, :foto)")
            .param("nombre", x.nombre)
            .param("aforoDisponible", x.aforoDisponible)
            .param("precioAlquiler", x.precioAlquiler)
            .param("foto", x.foto)
            .update()

    // Importación CSV: se respeta el ID que viene en el archivo
    fun insertConId(x: Escenario): Int =
        jdbcClient.sql("INSERT INTO escenarios (id, nombre, aforo_disponible, precio_alquiler, foto) VALUES (:id, :nombre, :aforoDisponible, :precioAlquiler, :foto)")
            .param("id", x.id)
            .param("nombre", x.nombre)
            .param("aforoDisponible", x.aforoDisponible)
            .param("precioAlquiler", x.precioAlquiler)
            .param("foto", x.foto)
            .update()

    // Modificar: el ID solo se usa en el WHERE, nunca se cambia
    fun update(x: Escenario): Int =
        jdbcClient.sql("UPDATE escenarios SET nombre = :nombre, aforo_disponible = :aforoDisponible, precio_alquiler = :precioAlquiler, foto = :foto WHERE id = :id")
            .param("nombre", x.nombre)
            .param("aforoDisponible", x.aforoDisponible)
            .param("precioAlquiler", x.precioAlquiler)
            .param("foto", x.foto)
            .param("id", x.id)
            .update()

    // Borra una fila por su ID; devuelve cuántas filas se han borrado
    fun deleteById(id: Int): Int =
        jdbcClient.sql("DELETE FROM escenarios WHERE id = :id")
            .param("id", id)
            .update()

    // Vacía la tabla entera (se usa al reimportar el CSV)
    fun deleteAll(): Int =
        jdbcClient.sql("DELETE FROM escenarios").update()

    // Integridad: borra las filas de BANDAS_ESCENARIOS que apuntan a este registro
    fun deleteBandasEscenarios(id: Int): Int =
        jdbcClient.sql("DELETE FROM bandas_escenarios WHERE id_escenario = :id")
            .param("id", id)
            .update()

    fun deleteAllBandasEscenarios(): Int =
        jdbcClient.sql("DELETE FROM bandas_escenarios").update()

    fun contarBandasEscenarios(id: Int): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM bandas_escenarios WHERE id_escenario = :id")
            .param("id", id)
            .query(Int::class.javaObjectType)
            .single()
}
