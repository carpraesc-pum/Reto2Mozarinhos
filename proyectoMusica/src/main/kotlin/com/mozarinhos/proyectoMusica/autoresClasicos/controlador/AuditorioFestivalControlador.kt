/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.controlador

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AuditorioFestival
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AuditorioFestivalService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia AUDITORIOS_FESTIVALES
@Controller
class AuditorioFestivalControlador(private val servicio: AuditorioFestivalService) {

    // Listado (JOIN con nombres)
    @GetMapping("/autores/auditorios-festivales")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "autores/auditorioFestivalLista"
    }

    // Formulario de alta con los <select>
    @GetMapping("/autores/auditorios-festivales/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", AuditorioFestival())
        prepararAlta(model)
        return "autores/auditorioFestivalForm"
    }

    // Recibe el alta, valida y guarda
    @PostMapping("/autores/auditorios-festivales/guardar")
    fun guardar(@ModelAttribute("x") x: AuditorioFestival, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAlta(x)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "autores/auditorioFestivalForm"
        }
        servicio.crear(x)
        redirect.addFlashAttribute("mensaje", "Relación añadida correctamente.")
        return "redirect:/autores/auditorios-festivales"
    }

    // Formulario de edición: solo los atributos propios
    @GetMapping("/autores/auditorios-festivales/editar/{idIzq}/{idDer}")
    fun editar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("x", x)
        prepararEdicion(model, x)
        return "autores/auditorioFestivalForm"
    }

    // Recibe la edición (los IDs van ocultos y no cambian)
    @PostMapping("/autores/auditorios-festivales/actualizar")
    fun actualizar(@ModelAttribute("x") x: AuditorioFestival, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAtributos(x)
        if (error != null) {
            prepararEdicion(model, x)
            model.addAttribute("error", error)
            return "autores/auditorioFestivalForm"
        }
        if (!servicio.modificar(x)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación modificada correctamente.")
        return "redirect:/autores/auditorios-festivales"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/autores/auditorios-festivales/borrar/{idIzq}/{idDer}")
    fun confirmarBorrado(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("titulo", "Borrar relación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la relación entre \"" + servicio.nombreIzquierda(x.idAuditorio) + "\" y \"" + servicio.nombreDerecha(x.idFestival) + "\"?")
        model.addAttribute("detalle", "Los dos registros no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/autores/auditorios-festivales/borrar/" + x.idAuditorio + "/" + x.idFestival)
        model.addAttribute("volver", "/autores/auditorios-festivales")
        return "autores/confirmarBorrado"
    }

    // Paso 2 del borrado (solo por POST)
    @PostMapping("/autores/auditorios-festivales/borrar/{idIzq}/{idDer}")
    fun borrar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model, redirect: RedirectAttributes): String {
        val a = idIzq.toIntOrNull()
        val b = idDer.toIntOrNull()
        if (a == null || b == null || !servicio.borrar(a, b)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación borrada correctamente.")
        return "redirect:/autores/auditorios-festivales"
    }

    // Convierte los IDs de la URL a número y busca la relación
    private fun buscar(idIzq: String, idDer: String): AuditorioFestival? {
        val a = idIzq.toIntOrNull() ?: return null
        val b = idDer.toIntOrNull() ?: return null
        return servicio.buscar(a, b)
    }

    private fun prepararAlta(model: Model) {
        model.addAttribute("titulo", "Nueva relación")
        model.addAttribute("modoEdicion", false)
        model.addAttribute("opcionesIzq", servicio.opcionesIzquierda())
        model.addAttribute("opcionesDer", servicio.opcionesDerecha())
    }

    private fun prepararEdicion(model: Model, x: AuditorioFestival) {
        model.addAttribute("titulo", "Editar relación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreIzq", servicio.nombreIzquierda(x.idAuditorio))
        model.addAttribute("nombreDer", servicio.nombreDerecha(x.idFestival))
    }

    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "autores/error"
    }
}
