/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.controller

import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaInstrumento
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaInstrumentoService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia TIENDAS_INSTRUMENTOS
@Controller
class TiendaInstrumentoController(private val servicio: TiendaInstrumentoService) {

    // Listado (JOIN con nombres)
    @GetMapping("/ventas")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "instrumentos/tiendaInstrumentoLista"
    }

    // Formulario de alta con los <select>
    @GetMapping("/ventas/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", TiendaInstrumento())
        prepararAlta(model)
        return "instrumentos/tiendaInstrumentoForm"
    }

    // Recibe el alta, valida y guarda
    @PostMapping("/ventas/guardar")
    fun guardar(@ModelAttribute("x") x: TiendaInstrumento, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAlta(x)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "instrumentos/tiendaInstrumentoForm"
        }
        servicio.crear(x)
        redirect.addFlashAttribute("mensaje", "Relación añadida correctamente.")
        return "redirect:/ventas"
    }

    // Formulario de edición: solo los atributos propios
    @GetMapping("/ventas/editar/{idIzq}/{idDer}")
    fun editar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("x", x)
        prepararEdicion(model, x)
        return "instrumentos/tiendaInstrumentoForm"
    }

    // Recibe la edición (los IDs van ocultos y no cambian)
    @PostMapping("/ventas/actualizar")
    fun actualizar(@ModelAttribute("x") x: TiendaInstrumento, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAtributos(x)
        if (error != null) {
            prepararEdicion(model, x)
            model.addAttribute("error", error)
            return "instrumentos/tiendaInstrumentoForm"
        }
        if (!servicio.modificar(x)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación modificada correctamente.")
        return "redirect:/ventas"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/ventas/borrar/{idIzq}/{idDer}")
    fun confirmarBorrado(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("titulo", "Borrar relación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la relación entre \"" + servicio.nombreIzquierda(x.idTienda) + "\" y \"" + servicio.nombreDerecha(x.idInstrumento) + "\"?")
        model.addAttribute("detalle", "Los dos registros no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/ventas/borrar/" + x.idTienda + "/" + x.idInstrumento)
        model.addAttribute("volver", "/ventas")
        return "instrumentos/confirmarBorrado"
    }

    // Paso 2 del borrado (solo por POST)
    @PostMapping("/ventas/borrar/{idIzq}/{idDer}")
    fun borrar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model, redirect: RedirectAttributes): String {
        val a = idIzq.toIntOrNull()
        val b = idDer.toIntOrNull()
        if (a == null || b == null || !servicio.borrar(a, b)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación borrada correctamente.")
        return "redirect:/ventas"
    }

    // Convierte los IDs de la URL a número y busca la relación
    private fun buscar(idIzq: String, idDer: String): TiendaInstrumento? {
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

    private fun prepararEdicion(model: Model, x: TiendaInstrumento) {
        model.addAttribute("titulo", "Editar relación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreIzq", servicio.nombreIzquierda(x.idTienda))
        model.addAttribute("nombreDer", servicio.nombreDerecha(x.idInstrumento))
    }

    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "instrumentos/error"
    }
}
