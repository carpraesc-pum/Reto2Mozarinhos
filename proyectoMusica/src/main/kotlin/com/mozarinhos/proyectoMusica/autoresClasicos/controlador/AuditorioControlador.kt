/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.controlador

import com.mozarinhos.proyectoMusica.autoresClasicos.model.Auditorio
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AuditorioService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AutorAuditorioService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AuditorioFestivalService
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
class AuditorioControlador(
    private val servicio: AuditorioService,
    private val autorAuditorioService: AutorAuditorioService,
    private val auditorioFestivalService: AuditorioFestivalService
) {

    // Listado
    @GetMapping("/autores/auditorios")
    fun listar(model: Model): String {
        model.addAttribute("lista", servicio.listar())
        return "autores/auditorioLista"
    }

    // Botón "Importar CSV"
    @PostMapping("/autores/auditorios/importar")
    fun importar(redirect: RedirectAttributes): String {
        try {
            val total = servicio.importarCsv()
            redirect.addFlashAttribute("mensaje", "Importados " + total + " registros desde el CSV. Se han vaciado sus relaciones para no dejar datos huérfanos.")
        } catch (e: Exception) {
            redirect.addFlashAttribute("error", "No se pudo importar el CSV: " + e.message)
        }
        return "redirect:/autores/auditorios"
    }

    // Formulario vacío para crear
    @GetMapping("/autores/auditorios/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("x", Auditorio())
        prepararFormulario(model, "Nuevo auditorio")
        return "autores/auditorioForm"
    }

    // Detalle (con foto y sus relaciones)
    @GetMapping("/autores/auditorios/{id}")
    fun detalle(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        model.addAttribute("relAutorAuditorio", autorAuditorioService.listarPorRight(x.id))
        model.addAttribute("relAuditorioFestival", auditorioFestivalService.listarPorLeft(x.id))
        return "autores/auditorioDetalle"
    }

    // Formulario relleno para modificar
    @GetMapping("/autores/auditorios/editar/{id}")
    fun editar(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("x", x)
        prepararFormulario(model, "Editar auditorio")
        return "autores/auditorioForm"
    }

    // Recibe el formulario (crear o modificar), valida y guarda
    @PostMapping("/autores/auditorios/guardar")
    fun guardar(
        @ModelAttribute("x") x: Auditorio,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val esNuevo = x.id == 0
        val titulo = if (esNuevo) "Nuevo auditorio" else "Editar auditorio"
        val error = if (resultado.hasErrors()) "Revisa los datos: los campos numéricos deben ser números." else servicio.validar(x)
        if (error != null) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", error)
            return "autores/auditorioForm"
        }
        if (!esNuevo && servicio.buscar(x.id) == null) {
            return mostrarError(model, "No existe ningún registro con ID " + x.id + ".")
        }
        servicio.guardar(x)
        redirect.addFlashAttribute("mensaje", if (esNuevo) "Creado correctamente." else "Modificado correctamente.")
        return "redirect:/autores/auditorios"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/autores/auditorios/borrar/{id}")
    fun confirmarBorrado(@PathVariable("id") id: String, model: Model): String {
        val x = id.toIntOrNull()?.let { servicio.buscar(it) }
            ?: return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        model.addAttribute("titulo", "Borrar auditorio")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar \"" + x.nombre + "\"?")
        model.addAttribute("detalle", "También se borrarán " + servicio.contarRelaciones(x.id) + " fila(s) relacionadas para no dejar registros huérfanos.")
        model.addAttribute("accion", "/autores/auditorios/borrar/" + x.id)
        model.addAttribute("volver", "/autores/auditorios")
        return "autores/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra de verdad (solo por POST)
    @PostMapping("/autores/auditorios/borrar/{id}")
    fun borrar(@PathVariable("id") id: String, model: Model, redirect: RedirectAttributes): String {
        val idNumero = id.toIntOrNull() ?: return mostrarError(model, "ID no válido: " + id + ".")
        if (!servicio.borrar(idNumero)) return mostrarError(model, "No existe ningún registro con ID " + id + ".")
        redirect.addFlashAttribute("mensaje", "Borrado correctamente.")
        return "redirect:/autores/auditorios"
    }

    // Mete en el modelo el título y las opciones de los desplegables
    private fun prepararFormulario(model: Model, titulo: String) {
        model.addAttribute("titulo", titulo)
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "autores/error"
    }
}
