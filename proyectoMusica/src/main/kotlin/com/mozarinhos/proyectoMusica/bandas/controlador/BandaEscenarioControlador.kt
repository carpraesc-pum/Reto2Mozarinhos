/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandas.modelo.BandaEscenario
import com.mozarinhos.proyectoMusica.bandas.servicio.BandaEscenarioServicio
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia BANDAS_ESCENARIOS
@Controller
class BandaEscenarioControlador(private val servicio: BandaEscenarioServicio) {

    // Listado (JOIN con nombres)
    @GetMapping("/bandas/bandas-escenarios")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "bandas/bandaEscenarioLista"
    }

    // Formulario de alta con los <select>
    @GetMapping("/bandas/bandas-escenarios/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", BandaEscenario())
        prepararAlta(model)
        return "bandas/bandaEscenarioForm"
    }

    // Recibe el alta, valida y guarda
    @PostMapping("/bandas/bandas-escenarios/guardar")
    fun guardar(@ModelAttribute("x") x: BandaEscenario, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAlta(x)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "bandas/bandaEscenarioForm"
        }
        servicio.crear(x)
        redirect.addFlashAttribute("mensaje", "Relación añadida correctamente.")
        return "redirect:/bandas/bandas-escenarios"
    }

    // Formulario de edición: solo los atributos propios
    @GetMapping("/bandas/bandas-escenarios/editar/{idIzq}/{idDer}")
    fun editar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("x", x)
        prepararEdicion(model, x)
        return "bandas/bandaEscenarioForm"
    }

    // Recibe la edición (los IDs van ocultos y no cambian)
    @PostMapping("/bandas/bandas-escenarios/actualizar")
    fun actualizar(@ModelAttribute("x") x: BandaEscenario, resultado: BindingResult, model: Model, redirect: RedirectAttributes): String {
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validarAtributos(x)
        if (error != null) {
            prepararEdicion(model, x)
            model.addAttribute("error", error)
            return "bandas/bandaEscenarioForm"
        }
        if (!servicio.modificar(x)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación modificada correctamente.")
        return "redirect:/bandas/bandas-escenarios"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/bandas/bandas-escenarios/borrar/{idIzq}/{idDer}")
    fun confirmarBorrado(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model): String {
        val x = buscar(idIzq, idDer) ?: return mostrarError(model, "No existe esa relación.")
        model.addAttribute("titulo", "Borrar relación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la relación entre \"" + servicio.nombreIzquierda(x.idBanda) + "\" y \"" + servicio.nombreDerecha(x.idEscenario) + "\"?")
        model.addAttribute("detalle", "Los dos registros no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/bandas/bandas-escenarios/borrar/" + x.idBanda + "/" + x.idEscenario)
        model.addAttribute("volver", "/bandas/bandas-escenarios")
        return "bandas/confirmarBorrado"
    }

    // Paso 2 del borrado (solo por POST)
    @PostMapping("/bandas/bandas-escenarios/borrar/{idIzq}/{idDer}")
    fun borrar(@PathVariable("idIzq") idIzq: String, @PathVariable("idDer") idDer: String, model: Model, redirect: RedirectAttributes): String {
        val a = idIzq.toIntOrNull()
        val b = idDer.toIntOrNull()
        if (a == null || b == null || !servicio.borrar(a, b)) return mostrarError(model, "No existe esa relación.")
        redirect.addFlashAttribute("mensaje", "Relación borrada correctamente.")
        return "redirect:/bandas/bandas-escenarios"
    }

    // Convierte los IDs de la URL a número y busca la relación
    private fun buscar(idIzq: String, idDer: String): BandaEscenario? {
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

    private fun prepararEdicion(model: Model, x: BandaEscenario) {
        model.addAttribute("titulo", "Editar relación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreIzq", servicio.nombreIzquierda(x.idBanda))
        model.addAttribute("nombreDer", servicio.nombreDerecha(x.idEscenario))
    }

    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "bandas/error"
    }
}
