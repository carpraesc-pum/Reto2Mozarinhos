/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandas.modelo.InstrumentoBanda
import com.mozarinhos.proyectoMusica.bandas.servicio.InstrumentoBandaServicio
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia INSTRUMENTOS_BANDA
@Controller
class InstrumentoBandaControlador(private val servicio: InstrumentoBandaServicio) {

    // Listado (JOIN con nombres)
    @GetMapping("/bandas/instrumentos-banda")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "bandas/instrumentoBandaLista"
    }

    // Formulario de alta con los <select>
    @GetMapping("/bandas/instrumentos-banda/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", InstrumentoBanda())
        prepararAlta(model)
        return "bandas/instrumentoBandaForm"
    }

    // Recibe el alta, valida y guarda
    @PostMapping("/bandas/instrumentos-banda/guardar")
    fun guardar(@ModelAttribute("x") x: InstrumentoBanda, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAlta(x)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "bandas/instrumentoBandaForm"
        }
        servicio.crear(x)
        redirect.addFlashAttribute("mensaje", "Relación añadida correctamente.")
        return "redirect:/bandas/instrumentos-banda"
    }

    // Formulario de edición: solo los atributos propios
    @GetMapping("/bandas/instrumentos-banda/editar/{idIzq}/{idDer}")
    fun editar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("x", x)
        prepararEdicion(model, x)
        return "bandas/instrumentoBandaForm"
    }

    // Recibe la edición (los IDs van ocultos y no cambian)
    @PostMapping("/bandas/instrumentos-banda/actualizar")
    fun actualizar(@ModelAttribute("x") x: InstrumentoBanda, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAtributos(x)
        if (error != null) {
            prepararEdicion(model, x)
            model.addAttribute("error", error)
            return "bandas/instrumentoBandaForm"
        }
        if (!servicio.modificar(x)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación modificada correctamente.")
        return "redirect:/bandas/instrumentos-banda"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/bandas/instrumentos-banda/borrar/{idIzq}/{idDer}")
    fun confirmarBorrado(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("titulo", "Borrar relación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la relación entre \"" + servicio.nombreIzquierda(x.idBanda) + "\" y \"" + servicio.nombreDerecha(x.idInstrumento) + "\"?")
        model.addAttribute("detalle", "Los dos registros no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/bandas/instrumentos-banda/borrar/" + x.idBanda + "/" + x.idInstrumento)
        model.addAttribute("volver", "/bandas/instrumentos-banda")
        return "bandas/confirmarBorrado"
    }

    // Paso 2 del borrado (solo por POST)
    @PostMapping("/bandas/instrumentos-banda/borrar/{idIzq}/{idDer}")
    fun borrar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model, redirect: RedirectAttributes): String {
        val a = idIzq.toIntOrNull()
        val b = idDer.toIntOrNull()
        if (a == null || b == null || !servicio.borrar(a, b)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación borrada correctamente.")
        return "redirect:/bandas/instrumentos-banda"
    }

    // Convierte los IDs de la URL a número y busca la relación
    private fun buscar(idIzq: String, idDer: String): InstrumentoBanda? {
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

    private fun prepararEdicion(model: Model, x: InstrumentoBanda) {
        model.addAttribute("titulo", "Editar relación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreIzq", servicio.nombreIzquierda(x.idBanda))
        model.addAttribute("nombreDer", servicio.nombreDerecha(x.idInstrumento))
    }

    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "bandas/error"
    }
}
