package com.mozarinhos.proyectoMusica.bandas.repositorio

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

object DatabaseConnection {
    // Ajusta la ruta del archivo SQLite cuando tu compañero defina la ubicación final
    private const val URL_SQLITE = "jdbc:sqlite:proyecto_musica.db"

    fun conectarBD(): Connection {
        return try {
            Class.forName("org.sqlite.JDBC")
            val conn = DriverManager.getConnection(URL_SQLITE)
            conn.createStatement().use { stmt ->
                stmt.execute("PRAGMA foreign_keys = ON;")
            }
            conn
        } catch (e: ClassNotFoundException) {
            println("❌ No se ha encontrado el driver JDBC de SQLite.")
            throw e
        } catch (e: SQLException) {
            println("❌ Error al conectar con SQLite: ${e.message}")
            throw e
        }
    }
}