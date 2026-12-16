package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandas.modelo.Bandas
import com.mozarinhos.proyectoMusica.db.DatabaseConnection
import java.sql.Connection
import java.sql.Types

class BandaDao {

    private fun vaciarTablas(conn: Connection) {
        conn.createStatement().use { stmt ->
            stmt.executeUpdate("DELETE FROM bandas_escenarios")
            stmt.executeUpdate("DELETE FROM bandas_musicales")
        }
    }

    fun listarTodas(): List<Bandas> {
        val lista = mutableListOf<Bandas>()
        val sql = "SELECT id, nombre, genero, anio, num_ventas FROM bandas_musicales ORDER BY id"

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeQuery(sql).use { rs ->
                        while (rs.next()) {
                            val ventas = rs.getDouble("num_ventas")
                            lista.add(
                                Bandas(
                                    id = rs.getInt("id"),
                                    nombre = rs.getString("nombre"),
                                    genero = rs.getString("genero"),
                                    ano_fundacion = rs.getInt("anio"),
                                    ventas_millones = if (rs.wasNull()) null else ventas
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al consultar bandas: ${e.message}")
        }
        return lista
    }

    fun leerInformacion() {
        val bandas = listarTodas()
        println("\n--- LISTA DE BANDAS MUSICALES (SQLITE) ---")
        println(
            String.format(
                "%-5s | %-20s | %-15s | %-6s | %-15s",
                "ID", "Nombre", "Género", "Año", "Ventas"
            )
        )
        println("-".repeat(70))

        if (bandas.isEmpty()) {
            println("La tabla está vacía.")
            return
        }

        for (b in bandas) {
            val ventasStr = b.ventas_millones?.toString() ?: "N/A"
            println(
                String.format(
                    "%-5d | %-20s | %-15s | %-6d | %-15s",
                    b.id, b.nombre, b.genero, b.ano_fundacion, ventasStr
                )
            )
        }
    }

    fun obtenerNombrePorId(id: Int): String? {
        val sql = "SELECT nombre FROM bandas_musicales WHERE id = ?"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, id)
                    pstmt.executeQuery().use { rs ->
                        if (rs.next()) return rs.getString("nombre")
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al buscar el registro: ${e.message}")
        }
        return null
    }

    fun añadirRegistro(nombre: String, genero: String, anio: Int, ventas: Double?) {
        val sql = """
            INSERT INTO bandas_musicales (nombre, genero, anio, num_ventas)
            VALUES (?, ?, ?, ?)
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, nombre)
                    pstmt.setString(2, genero)
                    pstmt.setInt(3, anio)
                    if (ventas != null) pstmt.setDouble(4, ventas) else pstmt.setNull(4, Types.REAL)
                    pstmt.executeUpdate()
                    println("✅ ¡Registro añadido con éxito!")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al añadir el registro: ${e.message}")
        }
    }

    fun modificarRegistro(id: Int, nombre: String, genero: String, anio: Int, ventas: Double?) {
        val sql = """
            UPDATE bandas_musicales
            SET nombre = ?, genero = ?, anio = ?, num_ventas = ?
            WHERE id = ?
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, nombre)
                    pstmt.setString(2, genero)
                    pstmt.setInt(3, anio)
                    if (ventas != null) pstmt.setDouble(4, ventas) else pstmt.setNull(4, Types.REAL)
                    pstmt.setInt(5, id)

                    val filas = pstmt.executeUpdate()
                    if (filas > 0) println("✅ ¡Registro con ID $id actualizado correctamente!")
                    else println("❌ No se encontró la banda con ID $id.")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al modificar el registro: ${e.message}")
        }
    }

    fun eliminarRegistro(id: Int) {
        val sql = "DELETE FROM bandas_musicales WHERE id = ?"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, id)
                    val filas = pstmt.executeUpdate()
                    if (filas > 0) println("✅ ¡Registro con ID $id eliminado correctamente!")
                    else println("❌ No se encontró la banda con ID $id.")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al eliminar el registro: ${e.message}")
        }
    }

    fun reemplazarDatosIniciales(bandasIniciales: List<Bandas>) {
        val sql = """
            INSERT INTO bandas_musicales (nombre, genero, anio, num_ventas)
            VALUES (?, ?, ?, ?)
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.autoCommit = false
                try {
                    vaciarTablas(conn)
                    conn.prepareStatement(sql).use { pstmt ->
                        for (b in bandasIniciales) {
                            pstmt.setString(1, b.nombre)
                            pstmt.setString(2, b.genero)
                            pstmt.setInt(3, b.ano_fundacion)
                            if (b.ventas_millones != null) pstmt.setDouble(4, b.ventas_millones)
                            else pstmt.setNull(4, Types.REAL)
                            pstmt.executeUpdate()
                        }
                    }
                    conn.commit()
                    println("✅ Se cargaron ${bandasIniciales.size} bandas en SQLite.")
                } catch (e: Exception) {
                    conn.rollback()
                    throw e
                } finally {
                    conn.autoCommit = true
                }
            }
        } catch (e: Exception) {
            println("❌ Error al cargar bandas en SQLite: ${e.message}")
        }
    }
}