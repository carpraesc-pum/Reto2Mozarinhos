package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.bandasEscenarios.modelo.BandaEscenario
import com.mozarinhos.proyectoMusica.db.DatabaseConnection
import java.sql.SQLException

class BandaEscenarioDao {

    fun listarAsignaciones(): List<BandaEscenario> {
        val lista = mutableListOf<BandaEscenario>()
        val sql = """
            SELECT id_escenario, id_banda, entradas
            FROM bandas_escenarios
            ORDER BY id_escenario, id_banda
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeQuery(sql).use { rs ->
                        while (rs.next()) {
                            lista.add(
                                BandaEscenario(
                                    idEscenario = rs.getInt("id_escenario"),
                                    idBanda = rs.getInt("id_banda"),
                                    entradas = rs.getInt("entradas")
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al listar asignaciones: ${e.message}")
        }
        return lista
    }

    fun leerInformacionDetallada() {
        val sql = """
            SELECT be.id_escenario,
                   e.nombre AS nombre_escenario,
                   be.id_banda,
                   bm.nombre AS nombre_banda,
                   be.entradas
            FROM bandas_escenarios be
            LEFT JOIN escenarios e ON be.id_escenario = e.id_escenario
            LEFT JOIN bandas_musicales bm ON be.id_banda = bm.id
            ORDER BY be.id_escenario, be.id_banda
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeQuery(sql).use { rs ->
                        println("\n--- ASIGNACIONES BANDAS - ESCENARIOS (SQLITE) ---")
                        println(
                            String.format(
                                "%-10s | %-22s | %-8s | %-22s | %-10s",
                                "ID Esc.", "Escenario", "ID Banda", "Banda", "Entradas"
                            )
                        )
                        println("-".repeat(82))

                        var hay = false
                        while (rs.next()) {
                            hay = true
                            println(
                                String.format(
                                    "%-10d | %-22s | %-8d | %-22s | %-10d",
                                    rs.getInt("id_escenario"),
                                    rs.getString("nombre_escenario") ?: "Desconocido",
                                    rs.getInt("id_banda"),
                                    rs.getString("nombre_banda") ?: "Desconocida",
                                    rs.getInt("entradas")
                                )
                            )
                        }

                        if (!hay) {
                            println("No hay bandas asignadas a escenarios.")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al leer asignaciones detalladas: ${e.message}")
        }
    }

    fun existeAsignacion(idEscenario: Int, idBanda: Int): Boolean {
        val sql = """
            SELECT 1
            FROM bandas_escenarios
            WHERE id_escenario = ? AND id_banda = ?
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idEscenario)
                    pstmt.setInt(2, idBanda)
                    pstmt.executeQuery().use { rs -> return rs.next() }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al comprobar la asignación: ${e.message}")
            return false
        }
    }

    fun eliminarAsignacion(idEscenario: Int, idBanda: Int) {
        val sql = """
            DELETE FROM bandas_escenarios
            WHERE id_escenario = ? AND id_banda = ?
        """.trimIndent()

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idEscenario)
                    pstmt.setInt(2, idBanda)
                    val filas = pstmt.executeUpdate()
                    if (filas > 0) {
                        println("✅ ¡Asignación eliminada correctamente!")
                    } else {
                        println("❌ No se encontró la asignación para el escenario $idEscenario y la banda $idBanda.")
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al eliminar la asignación: ${e.message}")
        }
    }

    fun asignarBandaAEscenarioTransaccional(
        idEscenario: Int,
        idBanda: Int,
        entradas: Int
    ): Boolean {
        if (entradas <= 0) {
            println("❌ El número de entradas debe ser mayor que cero.")
            return false
        }

        return try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.autoCommit = false
                try {
                    val existeEscenario = conn.prepareStatement(
                        "SELECT 1 FROM escenarios WHERE id_escenario = ?"
                    ).use { pstmt ->
                        pstmt.setInt(1, idEscenario)
                        pstmt.executeQuery().use { it.next() }
                    }
                    if (!existeEscenario) {
                        throw SQLException("El escenario con ID $idEscenario no existe.")
                    }

                    val existeBanda = conn.prepareStatement(
                        "SELECT 1 FROM bandas_musicales WHERE id = ?"
                    ).use { pstmt ->
                        pstmt.setInt(1, idBanda)
                        pstmt.executeQuery().use { it.next() }
                    }
                    if (!existeBanda) {
                        throw SQLException("La banda con ID $idBanda no existe.")
                    }

                    val filasActualizadas = conn.prepareStatement(
                        """
                        UPDATE escenarios
                        SET aforo_disponible = aforo_disponible - ?
                        WHERE id_escenario = ?
                          AND aforo_disponible >= ?
                        """.trimIndent()
                    ).use { pstmt ->
                        pstmt.setInt(1, entradas)
                        pstmt.setInt(2, idEscenario)
                        pstmt.setInt(3, entradas)
                        pstmt.executeUpdate()
                    }
                    if (filasActualizadas == 0) {
                        throw SQLException("No hay aforo suficiente en el escenario.")
                    }

                    conn.prepareStatement(
                        """
                        INSERT INTO bandas_escenarios (id_escenario, id_banda, entradas)
                        VALUES (?, ?, ?)
                        """.trimIndent()
                    ).use { pstmt ->
                        pstmt.setInt(1, idEscenario)
                        pstmt.setInt(2, idBanda)
                        pstmt.setInt(3, entradas)
                        pstmt.executeUpdate()
                    }

                    conn.commit()
                    println("\n✅ ¡TRANSACCIÓN COMPLETADA CON ÉXITO!")
                    println("Banda ID: $idBanda | Escenario ID: $idEscenario | Entradas asignadas: $entradas")
                    true
                } catch (e: Exception) {
                    try {
                        conn.rollback()
                        println("\n⚠️ TRANSACCIÓN REVERTIDA. No se han guardado los cambios.")
                    } catch (rollbackEx: SQLException) {
                        println("❌ Error al realizar rollback: ${rollbackEx.message}")
                    }

                    val msg = e.message.orEmpty()
                    when {
                        msg.contains("Duplicate entry", ignoreCase = true) ||
                                msg.contains("UNIQUE constraint failed", ignoreCase = true) ||
                                msg.contains("PRIMARY KEY constraint failed", ignoreCase = true) ->
                            println("❌ Esta banda ya está asignada a este escenario.")
                        msg.contains("aforo suficiente", ignoreCase = true) ->
                            println("❌ No hay suficientes plazas disponibles.")
                        else ->
                            println("❌ Error en la transacción: $msg")
                    }
                    false
                } finally {
                    try {
                        conn.autoCommit = true
                    } catch (e: SQLException) {
                        println("❌ Error al restaurar autocommit: ${e.message}")
                    }
                }
            }
        } catch (e: SQLException) {
            println("❌ Error de conexión con SQLite: ${e.message}")
            false
        }
    }
}