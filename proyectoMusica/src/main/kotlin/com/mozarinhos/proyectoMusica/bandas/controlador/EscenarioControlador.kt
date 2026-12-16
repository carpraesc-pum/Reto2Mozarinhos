/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandas.modelo.Escenario
import com.mozarinhos.proyectoMusica.bandas.servicio.EscenarioServicio
import com.mozarinhos.proyectoMusica.bandas.servicio.BandaEscenarioServicio
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CONTROLADOR: recibe las peticiones del navegador (URLs), llama al servicio
// y elige qué plantilla HTML mostrar.
@Controller
class EscenarioControlador(
    private val servicio: EscenarioServicio,
    private val bandaEscenarioServicio: BandaEscenarioServicio
) {

    // Listado
    @GetMapping("/bandas/escenarios")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "bandas/escenarioLista"
    }

    // Botón "Importar CSV"
    @PostMapping("/bandas/escenarios/importar")
    fun importar(redirect: RedirectAttributes): String {
        try {
            val total = servicio.importarCsv()
            redirect.addFlashAttribute("mensaje", "Importados " + total + " registros desde el CSV. Se han vaciado sus relaciones para no dejar datos huérfanos.")
        } catch (e: Exception) {
            redirect.addFlashAttribute("error", "No se pudo importar el CSV: " + e.message)
        }
        return "redirect:/bandas/escenarios"
    }

    // Formulario vacío para crear
    @GetMapping("/bandas/escenarios/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", Escenario())
        prepararFormulario(model, "Nuevo escenario")
        return "bandas/escenarioForm"
    }

    // Detalle (con foto y sus relaciones)
    @GetMapping("/bandas/escenarios/{id}")
    fun detalle(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        model.addAttribute("relBandaEscenario", bandaEscenarioServicio.listarPorRight(x.id))
        return "bandas/escenarioDetalle"
    }

    // Formulario relleno para modificar
    @GetMapping("/bandas/escenarios/editar/{id}")
    fun editar(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        prepararFormulario(model, "Editar escenario")
        return "bandas/escenarioForm"
    }

    // Recibe el formulario (crear o modificar), valida y guarda
    @PostMapping("/bandas/escenarios/guardar")
    fun guardar(
        @ModelAttribute("x") x: Escenario,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val esNuevo = x.id == 0
        val titulo = if (esNuevo) "Nuevo escenario" else "Editar escenario"
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validar(x)
        if (error != null) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", error)
            return "bandas/escenarioForm"
        }
        if (!esNuevo && servicio.buscar(x.id) == null) {
            return mostrarError(model, "No existe ningún registro con ID " + x.id + ".")
        }
        servicio.guardar(x)
        redirect.addFlashAttribute("mensaje", if (esNuevo) "Creado correctamente." else "Modificado correctamente.")
        return "redirect:/bandas/escenarios"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/bandas/escenarios/borrar/{id}")
    fun confirmarBorrado(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("titulo", "Borrar escenario")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar \"" + x.nombre + "\"?")
        model.addAttribute("detalle", "También se borrarán " + servicio.contarRelaciones(x.id) + " fila(s) relacionadas para no dejar registros huérfanos.")
        model.addAttribute("accion", "/bandas/escenarios/borrar/" + x.id)
        model.addAttribute("volver", "/bandas/escenarios")
        return "bandas/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra de verdad (solo por POST)
    @PostMapping("/bandas/escenarios/borrar/{id}")
    fun borrar(@PathVariable("id") id: String, model: Model, redirect: RedirectAttributes): String {
        val idNumero = id.toIntOrNull() ?: return mostrarError(model, "ID no válido: " + id + ".")
        if (!servicio.borrar(idNumero)) return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        redirect.addFlashAttribute("mensaje", "Borrado correctamente.")
        return "redirect:/bandas/escenarios"
    }

    // Mete en el modelo el título y las opciones de los desplegables
    private fun prepararFormulario(model: Model, titulo: String) {
        model.addAttribute("titulo", titulo)
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "bandas/error"
    }
}
