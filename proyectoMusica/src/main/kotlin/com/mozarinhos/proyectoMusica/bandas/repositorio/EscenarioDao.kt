package com.mozarinhos.proyectoMusica.bandas.repositorio

import com.mozarinhos.proyectoMusica.db.DatabaseConnection
import com.mozarinhos.proyectoMusica.escenarios.modelo.Escenarios

class EscenarioDao {

    fun listarTodos(): List<Escenarios> {
        val lista = mutableListOf<Escenarios>()
        val sql = "SELECT id_escenario, nombre, aforo_disponible FROM escenarios ORDER BY id_escenario"

        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.executeQuery(sql).use { rs ->
                        while (rs.next()) {
                            lista.add(
                                Escenarios(
                                    id = rs.getInt("id_escenario"),
                                    nombre = rs.getString("nombre"),
                                    aforoDisponible = rs.getInt("aforo_disponible")
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al consultar escenarios: ${e.message}")
        }
        return lista
    }

    fun leerInformacion() {
        val escenarios = listarTodos()
        println("\n--- LISTA DE ESCENARIOS (SQLITE) ---")
        println(
            String.format(
                "%-12s | %-25s | %-15s",
                "ID Escenario", "Nombre Escenario", "Aforo Disponible"
            )
        )
        println("-".repeat(60))

        if (escenarios.isEmpty()) {
            println("No hay escenarios registrados.")
            return
        }

        for (e in escenarios) {
            println(
                String.format(
                    "%-12d | %-25s | %-15d",
                    e.id, e.nombre, e.aforoDisponible
                )
            )
        }
    }

    fun añadirEscenario(nombre: String, aforo: Int) {
        val sql = "INSERT INTO escenarios (nombre, aforo_disponible) VALUES (?, ?)"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, nombre)
                    pstmt.setInt(2, aforo)
                    pstmt.executeUpdate()
                    println("✅ ¡Escenario añadido con éxito!")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al añadir escenario: ${e.message}")
        }
    }

    fun modificarEscenario(id: Int, nombre: String, aforo: Int) {
        val sql = "UPDATE escenarios SET nombre = ?, aforo_disponible = ? WHERE id_escenario = ?"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, nombre)
                    pstmt.setInt(2, aforo)
                    pstmt.setInt(3, id)
                    val filas = pstmt.executeUpdate()
                    if (filas > 0) println("✅ ¡Escenario actualizado correctamente!")
                    else println("❌ No se encontró el escenario con ID $id.")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al modificar escenario: ${e.message}")
        }
    }

    fun eliminarEscenario(id: Int) {
        val sql = "DELETE FROM escenarios WHERE id_escenario = ?"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, id)
                    val filas = pstmt.executeUpdate()
                    if (filas > 0) println("✅ ¡Escenario con ID $id eliminado correctamente!")
                    else println("❌ No se encontró el escenario con ID $id.")
                }
            }
        } catch (e: Exception) {
            println("❌ Error al eliminar escenario: ${e.message}")
        }
    }

    fun existeEscenario(id: Int): Boolean {
        val sql = "SELECT 1 FROM escenarios WHERE id_escenario = ?"
        try {
            DatabaseConnection.conectarBD().use { conn ->
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, id)
                    pstmt.executeQuery().use { rs -> return rs.next() }
                }
            }
        } catch (e: Exception) {
            println("❌ Error al comprobar el escenario: ${e.message}")
            return false
        }
    }
}