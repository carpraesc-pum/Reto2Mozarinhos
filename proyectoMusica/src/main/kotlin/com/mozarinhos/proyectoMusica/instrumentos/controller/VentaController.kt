/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.controller

import com.mozarinhos.proyectoMusica.instrumentos.model.Venta
import com.mozarinhos.proyectoMusica.instrumentos.service.*
import org.springframework.http.ResponseEntity
import org.springframework.http.MediaType
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/ventas")
class VentaController(
    private val service: VentaService,
    private val instrumentos: InstrumentoService,
    private val tiendas: TiendaService
) {
    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("lista", service.listar())
        return "ventas/lista"
    }

    @GetMapping("/nuevo")
    fun nuevo(model: Model) = formulario(model, Venta(), false)

    @GetMapping("/editar/{i}/{t}")
    fun editar(@PathVariable i: Int, @PathVariable t: Int, model: Model): String {
        val venta = service.buscar(i, t) ?: return "redirect:/ventas"
        return formulario(model, venta, true)
    }

    private fun formulario(model: Model, venta: Venta, edicion: Boolean): String {
        model.addAttribute("venta", venta)
        model.addAttribute("edicion", edicion)
        model.addAttribute("instrumentos", instrumentos.listar())
        model.addAttribute("tiendas", tiendas.listar())
        return "ventas/form"
    }

    @PostMapping("/crear")
    fun crear(@ModelAttribute v: Venta, ra: RedirectAttributes): String {
        val mensaje = if (service.crear(v) == 1) "Venta creada" else "Esa venta ya existe: edítala"
        ra.addFlashAttribute("mensaje", mensaje)
        return "redirect:/ventas"
    }

    @PostMapping("/actualizar")
    fun actualizar(@ModelAttribute v: Venta, ra: RedirectAttributes): String {
        service.actualizar(v)
        ra.addFlashAttribute("mensaje", "Cantidad modificada")
        return "redirect:/ventas"
    }

    @PostMapping("/borrar/{i}/{t}")
    fun borrar(@PathVariable i: Int, @PathVariable t: Int, ra: RedirectAttributes): String {
        service.borrar(i, t)
        ra.addFlashAttribute("mensaje", "Venta borrada")
        return "redirect:/ventas"
    }

    @GetMapping("/informe")
    fun informe() = ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=informe_ventas.pdf")
        .contentType(MediaType.APPLICATION_PDF)
        .body(service.informe())
}
