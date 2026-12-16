/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.controller

import com.mozarinhos.proyectoMusica.instrumentos.model.Instrumento
import com.mozarinhos.proyectoMusica.instrumentos.service.InstrumentoService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/instrumentos")
class InstrumentoController(private val service: InstrumentoService) {

    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("lista", service.listar())
        return "instrumentos/lista"
    }

    @GetMapping("/{id}")
    fun detalle(@PathVariable id: Int, model: Model, ra: RedirectAttributes) = mostrar(id, "detalle", model, ra)

    @GetMapping("/editar/{id}")
    fun editar(@PathVariable id: Int, model: Model, ra: RedirectAttributes) = mostrar(id, "form", model, ra)

    private fun mostrar(id: Int, vista: String, model: Model, ra: RedirectAttributes): String {
        val x = service.buscar(id)
        if (x == null) {
            ra.addFlashAttribute("mensaje", "El registro no existe")
            return "redirect:/instrumentos"
        }
        model.addAttribute("instrumento", x)
        return "instrumentos/$vista"
    }

    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("instrumento", Instrumento())
        return "instrumentos/form"
    }

    @PostMapping("/guardar")
    fun guardar(@ModelAttribute x: Instrumento, ra: RedirectAttributes): String {
        service.guardar(x)
        ra.addFlashAttribute("mensaje", "Guardado correctamente")
        return "redirect:/instrumentos"
    }

    @PostMapping("/borrar/{id}")
    fun borrar(@PathVariable id: Int, ra: RedirectAttributes): String {
        service.borrar(id)
        ra.addFlashAttribute("mensaje", "Borrado correctamente")
        return "redirect:/instrumentos"
    }

    @PostMapping("/importar")
    fun importar(ra: RedirectAttributes): String {
        val mensaje = runCatching { "Importados ${service.importarCsv()} registros" }
            .getOrElse { "Error al importar el CSV: ${it.message}" }
        ra.addFlashAttribute("mensaje", mensaje)
        return "redirect:/instrumentos"
    }
}
