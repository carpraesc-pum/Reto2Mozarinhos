/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.service

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorio
import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorioVista
import com.mozarinhos.proyectoMusica.autoresClasicos.model.OpcionAutorAuditorio
import com.mozarinhos.proyectoMusica.autoresClasicos.repositorio.AutorAuditorioRepositorio
import org.springframework.stereotype.Service
import java.time.LocalDate

// SERVICIO de la intermedia AUDITORIOS_AUTORES_CLASICOS: valida y usa el repositorio
@Service
class AutorAuditorioService(private val repo: AutorAuditorioRepositorio) {

    fun listar(): List<AutorAuditorioVista> = repo.findAllVista()
    fun listarPorLeft(id: Int): List<AutorAuditorioVista> = repo.findVistaByLeft(id)
    fun listarPorRight(id: Int): List<AutorAuditorioVista> = repo.findVistaByRight(id)
    fun buscar(idIzq: Int, idDer: Int): AutorAuditorio? = repo.findById(idIzq, idDer)
    fun opcionesIzquierda(): List<OpcionAutorAuditorio> = repo.opcionesIzquierda()
    fun opcionesDerecha(): List<OpcionAutorAuditorio> = repo.opcionesDerecha()

    // Nombres a partir de los IDs (para mostrar nombres, no IDs, al editar o borrar)
    fun nombreIzquierda(id: Int): String = opcionesIzquierda().find { it.id == id }?.nombre ?: "-"
    fun nombreDerecha(id: Int): String = opcionesDerecha().find { it.id == id }?.nombre ?: "-"

    // Alta: que existan los dos registros, que la relación no esté repetida y que el atributo sea válido
    fun validarAlta(x: AutorAuditorio): String? {
        if (opcionesIzquierda().none { it.id == x.idAutor }) return "Elige autor de la lista."
        if (opcionesDerecha().none { it.id == x.idAuditorio }) return "Elige auditorio de la lista."
        if (buscar(x.idAutor, x.idAuditorio) != null) return "Esa relación ya existe. Modifícala desde el listado."
        return validarAtributos(x)
    }

    // Comprueba el/los atributo(s) propio(s) de la relación
    fun validarAtributos(x: AutorAuditorio): String? {
        if (x.obraInterpretada.isBlank()) return "Obra interpretada no puede estar vacío."
        return null
    }

    fun crear(x: AutorAuditorio) {
        x.obraInterpretada = x.obraInterpretada.trim()
        repo.insert(x)
    }

    fun modificar(x: AutorAuditorio): Boolean {
        x.obraInterpretada = x.obraInterpretada.trim()
        return repo.update(x) > 0
    }

    fun borrar(idIzq: Int, idDer: Int): Boolean = repo.delete(idIzq, idDer) > 0
}
