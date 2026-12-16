package com.mozarinhos.proyectoMusica.autoresClasicos.repositorio


import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestivalDetalle
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioOption
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorioDetalle
import com.mozarinhos.proyectoMusica.autoresClasicos.model.FestivalOption
import com.mozarinhos.proyectoMusica.autoresClasicos.model.autoresClasicosModel
import org.springframework.stereotype.Repository
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException



@Repository
class autoresClasicosRepositorio {

    companion object {
        // Cambia el nombre del archivo si tu .sqlite se llama distinto
        const val URL_BD = "jdbc:sqlite:datos/musica.sqlite"
    }

    private fun conectarBD(): Connection? {
        return try {
            val conn = DriverManager.getConnection(URL_BD)
            conn.createStatement().use { it.execute("PRAGMA foreign_keys = ON") }
            conn
        } catch (e: SQLException) {
            println("Error al conectar con SQLite: ${e.message}")
            null
        }
    }

    // =========================================================
    // 1. CRUD DE AUTORES CLÁSICOS (tabla: autores_clasicos)
    // =========================================================

    fun listarAutores(texto: String? = null): List<autoresClasicosModel> {
        val lista = mutableListOf<autoresClasicosModel>()
        val sql = """
            SELECT * FROM autores_clasicos
            WHERE (? IS NULL OR ? = '' OR LOWER(nombre) LIKE LOWER(?) OR LOWER(obras_famosas) LIKE LOWER(?))
            ORDER BY id
        """.trimIndent()

        conectarBD()?.use { conn ->
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    val patron = "%${texto?.trim() ?: ""}%"
                    pstmt.setString(1, texto)
                    pstmt.setString(2, texto)
                    pstmt.setString(3, patron)
                    pstmt.setString(4, patron)

                    pstmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            lista.add(
                                autoresClasicosModel(
                                    id = rs.getInt("id"),
                                    nombre = rs.getString("nombre"),
                                    fechaNacimiento = rs.getString("fecha_nacimiento"),
                                    obrasFamosas = rs.getString("obras_famosas"),
                                    imagen = rs.getString("imagen")
                                )
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al listar autores: ${e.message}")
            }
        }
        return lista
    }

    fun consultarAutorPorId(id: Int): autoresClasicosModel? {
        var autor: autoresClasicosModel? = null
        conectarBD()?.use { conn ->
            try {
                conn.prepareStatement("SELECT * FROM autores_clasicos WHERE id = ?").use { pstmt ->
                    pstmt.setInt(1, id)
                    pstmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            autor = autoresClasicosModel(
                                id = rs.getInt("id"),
                                nombre = rs.getString("nombre"),
                                fechaNacimiento = rs.getString("fecha_nacimiento"),
                                obrasFamosas = rs.getString("obras_famosas"),
                                imagen = rs.getString("imagen")
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al consultar autor: ${e.message}")
            }
        }
        return autor
    }

    fun insertarAutor(autor: autoresClasicosModel): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                val sql = """
                    INSERT INTO autores_clasicos (nombre, fecha_nacimiento, obras_famosas, imagen)
                    VALUES (?, ?, ?, ?)
                """.trimIndent()
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, autor.nombre)
                    pstmt.setString(2, autor.fechaNacimiento)
                    pstmt.setString(3, autor.obrasFamosas)
                    pstmt.setString(4, autor.imagen)
                    exito = pstmt.executeUpdate() > 0
                }
            } catch (e: SQLException) {
                println("Error al insertar autor: ${e.message}")
            }
        }
        return exito
    }

    fun actualizarAutor(autor: autoresClasicosModel): Boolean {
        if (autor.id == null) return false
        var exito = false
        conectarBD()?.use { conn ->
            try {
                val sql = """
                    UPDATE autores_clasicos
                    SET nombre = ?, fecha_nacimiento = ?, obras_famosas = ?, imagen = ?
                    WHERE id = ?
                """.trimIndent()
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setString(1, autor.nombre)
                    pstmt.setString(2, autor.fechaNacimiento)
                    pstmt.setString(3, autor.obrasFamosas)
                    pstmt.setString(4, autor.imagen)
                    pstmt.setInt(5, autor.id)
                    exito = pstmt.executeUpdate() > 0
                }
            } catch (e: SQLException) {
                println("Error al actualizar autor: ${e.message}")
            }
        }
        return exito
    }

    fun eliminarAutorYRelaciones(idAutor: Int): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false
                conn.prepareStatement("DELETE FROM auditorios_autores_clasicos WHERE id_autores_clasicos = ?").use { pstmtRel ->
                    pstmtRel.setInt(1, idAutor)
                    pstmtRel.executeUpdate()
                }
                conn.prepareStatement("DELETE FROM autores_clasicos WHERE id = ?").use { pstmtAut ->
                    pstmtAut.setInt(1, idAutor)
                    exito = pstmtAut.executeUpdate() > 0
                }
                conn.commit()
            } catch (e: SQLException) {
                try {
                    conn.rollback()
                } catch (rollbackEx: SQLException) {
                    println("Error al revertir transacción: ${rollbackEx.message}")
                }
                println("Error al eliminar autor: ${e.message}")
            }
        }
        return exito
    }

    fun importarDesdeCSV(inputStream: InputStream): Int {
        var importados = 0
        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false
                conn.createStatement().use { stmt ->
                    stmt.executeUpdate("DELETE FROM auditorios_autores_clasicos")
                    stmt.executeUpdate("DELETE FROM autores_clasicos")
                }

                val sqlInsert = """
                    INSERT INTO autores_clasicos (id, nombre, fecha_nacimiento, obras_famosas, imagen)
                    VALUES (?, ?, ?, ?, ?)
                """.trimIndent()

                conn.prepareStatement(sqlInsert).use { pstmt ->
                    BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8)).useLines { lineas ->
                        lineas.drop(1).forEachIndexed { index, linea ->
                            if (linea.isNotBlank()) {
                                val partes = linea.split(";")
                                val id = if (partes.isNotEmpty()) partes[0].trim().toIntOrNull() else null
                                // Soporta tanto el CSV nuevo de 5 columnas como tu CSV antiguo de 6 (ignorando siglo)
                                if (partes.size >= 5 && id != null) {
                                    pstmt.setInt(1, id)
                                    pstmt.setString(2, partes[1].trim())
                                    if (partes.size >= 6) {
                                        pstmt.setString(3, partes[3].trim())
                                        pstmt.setString(4, partes[4].trim())
                                        pstmt.setString(5, partes[5].trim())
                                    } else {
                                        pstmt.setString(3, partes[2].trim())
                                        pstmt.setString(4, partes[3].trim())
                                        pstmt.setString(5, partes[4].trim())
                                    }
                                    pstmt.executeUpdate()
                                    importados++
                                } else {
                                    throw IllegalArgumentException("Línea ${index + 2} del CSV con formato inválido.")
                                }
                            }
                        }
                    }
                }
                conn.commit()
            } catch (e: Exception) {
                try {
                    conn.rollback()
                } catch (rollbackEx: SQLException) {
                    println("Error al revertir transacción: ${rollbackEx.message}")
                }
                importados = 0
                throw e
            }
        } ?: throw SQLException("No se pudo establecer conexión con la BD SQLite.")

        return importados
    }

    // =========================================================
    // 2. RELACIÓN: AUTORES CLÁSICOS N:M AUDITORIOS
    //    (tablas: auditorios, auditorios_autores_clasicos)
    // =========================================================

    fun listarAuditoriosDisponibles(): List<AuditorioOption> {
        val lista = mutableListOf<AuditorioOption>()
        conectarBD()?.use { conn ->
            try {
                conn.createStatement().use { stmt ->
                    stmt.executeQuery("SELECT id, nombre, ciudad, hora_concierto FROM auditorios ORDER BY nombre").use { rs ->
                        while (rs.next()) {
                            lista.add(
                                AuditorioOption(
                                    id = rs.getInt("id"),
                                    nombre = rs.getString("nombre"),
                                    ciudad = rs.getString("ciudad"),
                                    horaConcierto = rs.getString("hora_concierto")
                                )
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al listar auditorios: ${e.message}")
            }
        }
        return lista
    }

    fun listarAuditoriosDeAutor(idAutor: Int): List<AutorAuditorioDetalle> {
        val lista = mutableListOf<AutorAuditorioDetalle>()
        val sql = """
            SELECT aac.id_autores_clasicos,
                   aac.id_auditorios,
                   aud.nombre AS nombre_auditorio,
                   aud.ciudad AS ciudad_auditorio,
                   aud.hora_concierto,
                   aac.obra_interpretada
            FROM auditorios_autores_clasicos aac
            JOIN auditorios aud ON aac.id_auditorios = aud.id
            WHERE aac.id_autores_clasicos = ?
            ORDER BY aud.nombre
        """.trimIndent()

        conectarBD()?.use { conn ->
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idAutor)
                    pstmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            lista.add(
                                AutorAuditorioDetalle(
                                    idAutor = rs.getInt("id_autores_clasicos"),
                                    idAuditorio = rs.getInt("id_auditorios"),
                                    nombreAuditorio = rs.getString("nombre_auditorio"),
                                    ciudadAuditorio = rs.getString("ciudad_auditorio"),
                                    horaConcierto = rs.getString("hora_concierto"),
                                    obraInterpretada = rs.getString("obra_interpretada")
                                )
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al listar auditorios del autor: ${e.message}")
            }
        }
        return lista
    }

    fun asignarAuditorioAAutor(idAutor: Int, idAuditorio: Int, obraInterpretada: String): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false
                val sql = """
                    INSERT INTO auditorios_autores_clasicos (id_autores_clasicos, id_auditorios, obra_interpretada)
                    VALUES (?, ?, ?)
                """.trimIndent()
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idAutor)
                    pstmt.setInt(2, idAuditorio)
                    pstmt.setString(3, obraInterpretada)
                    exito = pstmt.executeUpdate() > 0
                }
                conn.commit()
            } catch (e: SQLException) {
                try {
                    conn.rollback()
                } catch (_: SQLException) {}
                throw IllegalArgumentException("No se pudo asignar el auditorio (puede que este autor ya esté asignado a ese auditorio).")
            }
        }
        return exito
    }

    fun eliminarAuditorioDeAutor(idAutor: Int, idAuditorio: Int): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                val sql = "DELETE FROM auditorios_autores_clasicos WHERE id_autores_clasicos = ? AND id_auditorios = ?"
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idAutor)
                    pstmt.setInt(2, idAuditorio)
                    exito = pstmt.executeUpdate() > 0
                }
            } catch (e: SQLException) {
                println("Error al eliminar relación autor-auditorio: ${e.message}")
            }
        }
        return exito
    }

    // =========================================================
    // 3. RELACIÓN: AUDITORIOS N:M FESTIVALES
    //    (tablas: festivales, auditorios_festivales)
    // =========================================================

    fun listarFestivalesDisponibles(): List<FestivalOption> {
        val lista = mutableListOf<FestivalOption>()
        conectarBD()?.use { conn ->
            try {
                conn.createStatement().use { stmt ->
                    stmt.executeQuery("SELECT id, nombre, ciudad FROM festivales ORDER BY nombre").use { rs ->
                        while (rs.next()) {
                            lista.add(
                                FestivalOption(
                                    id = rs.getInt("id"),
                                    nombre = rs.getString("nombre"),
                                    ciudad = rs.getString("ciudad")
                                )
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al listar festivales: ${e.message}")
            }
        }
        return lista
    }

    fun listarAuditoriosFestivales(): List<AuditorioFestivalDetalle> {
        val lista = mutableListOf<AuditorioFestivalDetalle>()
        val sql = """
            SELECT af.id_festival,
                   f.nombre AS nombre_festival,
                   f.ciudad AS ciudad_festival,
                   af.id_auditorio,
                   a.nombre AS nombre_auditorio,
                   a.ciudad AS ciudad_auditorio,
                   af.conciertos_festival_aditorio
            FROM auditorios_festivales af
            JOIN festivales f ON af.id_festival = f.id
            JOIN auditorios a ON af.id_auditorio = a.id
            ORDER BY f.nombre, a.nombre
        """.trimIndent()

        conectarBD()?.use { conn ->
            try {
                conn.createStatement().use { stmt ->
                    stmt.executeQuery(sql).use { rs ->
                        while (rs.next()) {
                            lista.add(
                                AuditorioFestivalDetalle(
                                    idFestival = rs.getInt("id_festival"),
                                    nombreFestival = rs.getString("nombre_festival"),
                                    ciudadFestival = rs.getString("ciudad_festival"),
                                    idAuditorio = rs.getInt("id_auditorio"),
                                    nombreAuditorio = rs.getString("nombre_auditorio"),
                                    ciudadAuditorio = rs.getString("ciudad_auditorio"),
                                    conciertosFestivalAuditorio = rs.getInt("conciertos_festival_aditorio")
                                )
                            )
                        }
                    }
                }
            } catch (e: SQLException) {
                println("Error al listar auditorios_festivales: ${e.message}")
            }
        }
        return lista
    }

    fun asignarAuditorioAFestival(idFestival: Int, idAuditorio: Int, conciertos: Int): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false
                val sql = """
                    INSERT INTO auditorios_festivales (id_festival, id_auditorio, conciertos_festival_aditorio)
                    VALUES (?, ?, ?)
                """.trimIndent()
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idFestival)
                    pstmt.setInt(2, idAuditorio)
                    pstmt.setInt(3, conciertos)
                    exito = pstmt.executeUpdate() > 0
                }
                conn.commit()
            } catch (e: SQLException) {
                try {
                    conn.rollback()
                } catch (_: SQLException) {}
                throw IllegalArgumentException("No se pudo vincular el auditorio al festival (puede que esa relación ya exista).")
            }
        }
        return exito
    }

    fun eliminarAuditorioDeFestival(idFestival: Int, idAuditorio: Int): Boolean {
        var exito = false
        conectarBD()?.use { conn ->
            try {
                val sql = "DELETE FROM auditorios_festivales WHERE id_festival = ? AND id_auditorio = ?"
                conn.prepareStatement(sql).use { pstmt ->
                    pstmt.setInt(1, idFestival)
                    pstmt.setInt(2, idAuditorio)
                    exito = pstmt.executeUpdate() > 0
                }
            } catch (e: SQLException) {
                println("Error al eliminar relación auditorio-festival: ${e.message}")
            }
        }
        return exito
    }
}