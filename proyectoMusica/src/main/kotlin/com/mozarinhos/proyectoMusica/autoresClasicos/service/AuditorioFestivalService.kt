/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.service

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestival
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestivalVista
import com.mozarinhos.proyectoMusica.autoresClasicos.model.OpcionAuditorioFestival
import com.mozarinhos.proyectoMusica.autoresClasicos.repositorio.AuditorioFestivalRepositorio
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia AUDITORIOS_FESTIVALES: valida y usa el repositorio
@Service
class AuditorioFestivalService(private val repo: AuditorioFestivalRepositorio) {

    fun listar(): List<AuditorioFestivalVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<AuditorioFestivalVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<AuditorioFestivalVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): AuditorioFestival? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionAuditorioFestival> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionAuditorioFestival> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: AuditorioFestival): String? {
        if (opcionesIzquierda().none { it.id == x.idAuditorio }) return "Elige auditorio de la lista."
        if (opcionesDerecha().none { it.id == x.idFestival }) return "Elige festival de la lista."
        if (buscar(x.idAuditorio, x.idFestival) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: AuditorioFestival): String? {
        if (x.conciertos <= 0) return "Nº de conciertos debe ser mayor que 0."
        return null
    }

    fun crear(x: AuditorioFestival) {

        repo.insert(x)
    }

    fun modificar(x: AuditorioFestival): Boolean {

        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
