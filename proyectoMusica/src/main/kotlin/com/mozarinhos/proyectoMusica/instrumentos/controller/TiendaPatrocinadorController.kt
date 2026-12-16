package com.mozarinhos.proyectoMusica.instrumentos.controller

/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */

import com.mozarinhos.proyectoMusica.festivales.services.PatrocinadorService
import com.mozarinhos.proyectoMusica.instrumentos.model.TiendaPatrocinador
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaPatrocinadorService
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/tiendas-patrocinadores")
class TiendaPatrocinadorController(
    private val service: TiendaPatrocinadorService,
    private val tiendas: TiendaService,
    private val patrocinadores: PatrocinadorService
) {
    @GetMapping
    fun listar(model: Model): String {
        model.addAttribute("lista", service.listar())
        return "tiendaspatrocinadores/lista"
    }

    @GetMapping("/nuevo")
    fun nuevo(model: Model) = formulario(model, TiendaPatrocinador(), false)

    @GetMapping("/editar/{idTienda}/{idPatrocinador}")
    fun editar(
        @PathVariable idTienda: Int,
        @PathVariable idPatrocinador: Int,
        model: Model,
        ra: RedirectAttributes
    ): String {
        val relacion = service.buscar(idTienda, idPatrocinador)
            ?: return volver(ra, "Ese patrocinio no existe")
        return formulario(model, relacion, true)
    }

    @PostMapping("/crear")
    fun crear(
        @ModelAttribute("relacion") relacion: TiendaPatrocinador,
        resultado: BindingResult,
        model: Model,
        ra: RedirectAttributes
    ): String {
        val error = when {
            resultado.hasErrors() -> "Revisa los datos: el importe debe ser un número"
            tiendas.buscar(relacion.idTienda) == null -> "Elige una tienda"
            patrocinadores.buscar(relacion.idPatrocinador) == null -> "Elige un patrocinador"
            relacion.importe <= 0 -> "El importe debe ser mayor que 0"
            !service.crear(relacion) -> "Ese patrocinio ya existe: modifícalo desde el listado"
            else -> return volver(ra, "Patrocinio creado correctamente")
        }
        model.addAttribute("error", error)
        return formulario(model, relacion, false)
    }

    @PostMapping("/actualizar")
    fun actualizar(
        @ModelAttribute("relacion") relacion: TiendaPatrocinador,
        resultado: BindingResult,
        model: Model,
        ra: RedirectAttributes
    ): String {
        if (resultado.hasErrors() || relacion.importe <= 0) {
            model.addAttribute("error", "El importe debe ser un número mayor que 0")
            return formulario(model, relacion, true)
        }
        val mensaje = if (service.actualizar(relacion)) "Importe modificado correctamente"
        else "Ese patrocinio no existe"
        return volver(ra, mensaje)
    }

    @PostMapping("/borrar/{idTienda}/{idPatrocinador}")
    fun borrar(@PathVariable idTienda: Int, @PathVariable idPatrocinador: Int, ra: RedirectAttributes): String {
        val mensaje = if (service.borrar(idTienda, idPatrocinador)) "Patrocinio borrado correctamente"
        else "Ese patrocinio no existe"
        return volver(ra, mensaje)
    }

    private fun formulario(model: Model, relacion: TiendaPatrocinador, edicion: Boolean): String {
        model.addAttribute("relacion", relacion)
        model.addAttribute("edicion", edicion)
        model.addAttribute("tiendas", tiendas.listar())
        model.addAttribute("patrocinadores", patrocinadores.listar())
        return "tiendaspatrocinadores/form"
    }

    private fun volver(ra: RedirectAttributes, mensaje: String): String {
        ra.addFlashAttribute("mensaje", mensaje)
        return "redirect:/tiendas-patrocinadores"
    }
}