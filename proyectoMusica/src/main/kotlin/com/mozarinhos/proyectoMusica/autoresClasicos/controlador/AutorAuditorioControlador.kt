/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.controlador

import com.mozarinhos.proyectoMusica.autoresClasicos.model.AutorAuditorio
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AutorAuditorioService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia AUDITORIOS_AUTORES_CLASICOS
@Controller
class AutorAuditorioControlador(private val servicio: AutorAuditorioService) {

    // Listado (JOIN con nombres)
    @GetMapping("/autores/conciertos")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "autores/autorAuditorioLista"
    }

    // Formulario de alta con los <select>
    @GetMapping("/autores/conciertos/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", AutorAuditorio())
        prepararAlta(model)
        return "autores/autorAuditorioForm"
    }

    // Recibe el alta, valida y guarda
    @PostMapping("/autores/conciertos/guardar")
    fun guardar(@ModelAttribute("x") x: AutorAuditorio, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAlta(x)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "autores/autorAuditorioForm"
        }
        servicio.crear(x)
        redirect.addFlashAttribute("mensaje", "Relación añadida correctamente.")
        return "redirect:/autores/conciertos"
    }

    // Formulario de edición: solo los atributos propios
    @GetMapping("/autores/conciertos/editar/{idIzq}/{idDer}")
    fun editar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("x", x)
        prepararEdicion(model, x)
        return "autores/autorAuditorioForm"
    }

    // Recibe la edición (los IDs van ocultos y no cambian)
    @PostMapping("/autores/conciertos/actualizar")
    fun actualizar(@ModelAttribute("x") x: AutorAuditorio, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAtributos(x)
        if (error != null) {
            prepararEdicion(model, x)
            model.addAttribute("error", error)
            return "autores/autorAuditorioForm"
        }
        if (!servicio.modificar(x)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación modificada correctamente.")
        return "redirect:/autores/conciertos"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/autores/conciertos/borrar/{idIzq}/{idDer}")
    fun confirmarBorrado(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("titulo", "Borrar relación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la relación entre \"" + servicio.nombreIzquierda(x.idAutor) + "\" y \"" + servicio.nombreDerecha(x.idAuditorio) + "\"?")
        model.addAttribute("detalle", "Los dos registros no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/autores/conciertos/borrar/" + x.idAutor + "/" + x.idAuditorio)
        model.addAttribute("volver", "/autores/conciertos")
        return "autores/confirmarBorrado"
    }

    // Paso 2 del borrado (solo por POST)
    @PostMapping("/autores/conciertos/borrar/{idIzq}/{idDer}")
    fun borrar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model, redirect: RedirectAttributes): String {
        val a = idIzq.toIntOrNull()
        val b = idDer.toIntOrNull()
        if (a == null || b == null || !servicio.borrar(a, b)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación borrada correctamente.")
        return "redirect:/autores/conciertos"
    }

    // Convierte los IDs de la URL a número y busca la relación
    private fun buscar(idIzq: String, idDer: String): AutorAuditorio? {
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

    private fun prepararEdicion(model: Model, x: AutorAuditorio) {
        model.addAttribute("titulo", "Editar relación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreIzq", servicio.nombreIzquierda(x.idAutor))
        model.addAttribute("nombreDer", servicio.nombreDerecha(x.idAuditorio))
    }

    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "autores/error"
    }
}
