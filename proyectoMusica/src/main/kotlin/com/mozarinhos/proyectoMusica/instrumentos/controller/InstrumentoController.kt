/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.controller

import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import com.mozarinhos.proyectoMusica.instrumentos.service.InstrumentoService
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaInstrumentoService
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
class InstrumentoController(
    private val servicio: InstrumentoService,
    private val tiendaInstrumentoService: TiendaInstrumentoService
) {

    // Listado
    @GetMapping("/instrumentos")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "instrumentos/instrumentoLista"
    }

    // Botón "Importar CSV"
    @PostMapping("/instrumentos/importar")
    fun importar(redirect: RedirectAttributes): String {
        try {
            val total = servicio.importarCsv()
            redirect.addFlashAttribute("mensaje", "Importados " + total + " registros desde el CSV. Se han vaciado sus relaciones para no dejar datos huérfanos.")
        } catch (e: Exception) {
            redirect.addFlashAttribute("error", "No se pudo importar el CSV: " + e.message)
        }
        return "redirect:/instrumentos"
    }

    // Formulario vacío para crear
    @GetMapping("/instrumentos/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", Instrumento())
        prepararFormulario(model, "Nuevo instrumento")
        return "instrumentos/instrumentoForm"
    }

    // Detalle (con foto y sus relaciones)
    @GetMapping("/instrumentos/{id}")
    fun detalle(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        model.addAttribute("relTiendaInstrumento", tiendaInstrumentoService.listarPorRight(x.id))
        return "instrumentos/instrumentoDetalle"
    }

    // Formulario relleno para modificar
    @GetMapping("/instrumentos/editar/{id}")
    fun editar(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        prepararFormulario(model, "Editar instrumento")
        return "instrumentos/instrumentoForm"
    }

    // Recibe el formulario (crear o modificar), valida y guarda
    @PostMapping("/instrumentos/guardar")
    fun guardar(
        @ModelAttribute("x") x: Instrumento,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val esNuevo = x.id == 0
        val titulo = if (esNuevo) "Nuevo instrumento" else "Editar instrumento"
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validar(x)
        if (error != null) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", error)
            return "instrumentos/instrumentoForm"
        }
        if (!esNuevo && servicio.buscar(x.id) == null) {
            return mostrarError(model, "No existe ningún registro con ID " + x.id + ".")
        }
        servicio.guardar(x)
        redirect.addFlashAttribute("mensaje", if (esNuevo) "Creado correctamente." else "Modificado correctamente.")
        return "redirect:/instrumentos"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/instrumentos/borrar/{id}")
    fun confirmarBorrado(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("titulo", "Borrar instrumento")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar \"" + x.nombre + "\"?")
        model.addAttribute("detalle", "También se borrarán " + servicio.contarRelaciones(x.id) + " fila(s) relacionadas para no dejar registros huérfanos.")
        model.addAttribute("accion", "/instrumentos/borrar/" + x.id)
        model.addAttribute("volver", "/instrumentos")
        return "instrumentos/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra de verdad (solo por POST)
    @PostMapping("/instrumentos/borrar/{id}")
    fun borrar(@PathVariable("id") id: String, model: Model, redirect: RedirectAttributes): String {
        val idNumero = id.toIntOrNull() ?: return mostrarError(model, "ID no válido: " + id + ".")
        if (!servicio.borrar(idNumero)) return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        redirect.addFlashAttribute("mensaje", "Borrado correctamente.")
        return "redirect:/instrumentos"
    }

    // Mete en el modelo el título y las opciones de los desplegables
    private fun prepararFormulario(model: Model, titulo: String) {
        model.addAttribute("titulo", titulo)
        model.addAttribute("familias", servicio.familias)
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "instrumentos/error"
    }
}
