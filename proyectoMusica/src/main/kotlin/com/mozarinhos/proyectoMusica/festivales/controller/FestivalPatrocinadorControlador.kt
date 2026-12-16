/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.controller

import com.mozarinhos.proyectoMusica.festivales.model.FestivalPatrocinador
import com.mozarinhos.proyectoMusica.festivales.services.FestivalPatrocinadorService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalService
import com.mozarinhos.proyectoMusica.festivales.services.PatrocinadorService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la  intermedia FESTIVALES_PATROCINADORES
@Controller
class FestivalPatrocinadorControlador(
    private val festivalPatrocinadorService: FestivalPatrocinadorService,
    private val festivalService: FestivalService,
    private val patrocinadorService: PatrocinadorService
) {

    // Listado de patrocinios (JOIN con nombres)
    @GetMapping("/festivales/patrocinios")
    fun listar(model: Model): String {
        model.addAttribute("patrocinios", festivalPatrocinadorService.listar())
        return "festivales/patrocinios"
    }

    // Formulario de alta con los <select> de festival y patrocinador
    @GetMapping("/festivales/patrocinios/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("patrocinio", FestivalPatrocinador())
        prepararAlta(model)
        return "festivales/patrocinioForm"
    }

    // Recibe el alta, valida (que existan y no esté repetido) y guarda
    @PostMapping("/festivales/patrocinios/guardar")
    fun guardar(
        @ModelAttribute("patrocinio") patrocinio: FestivalPatrocinador,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        if (resultado.hasErrors()) {
            prepararAlta(model)
            model.addAttribute("error", "Revisa los datos: el importe debe ser un número.")
            return "festivales/patrocinioForm"
        }
        val error = festivalPatrocinadorService.validarAlta(patrocinio)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "festivales/patrocinioForm"
        }
        festivalPatrocinadorService.crear(patrocinio)
        redirect.addFlashAttribute("mensaje", "Patrocinio añadido correctamente.")
        return "redirect:/festivales/patrocinios"
    }

    // Formulario de edición: solo se puede cambiar el importe
    @GetMapping("/festivales/patrocinios/editar/{idFestival}/{idPatrocinador}")
    fun editar(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idPatrocinador") idPatrocinador: String,
        model: Model
    ): String {
        val patrocinio = buscar(idFestival, idPatrocinador)
            ?: return mostrarError(model, "No existe ese patrocinio.")
        model.addAttribute("patrocinio", patrocinio)
        prepararEdicion(model, patrocinio)
        return "festivales/patrocinioForm"
    }

    // Solo cambia el importe; los IDs van ocultos y no se modifican
    @PostMapping("/festivales/patrocinios/actualizar")
    fun actualizar(
        @ModelAttribute("patrocinio") patrocinio: FestivalPatrocinador,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        if (resultado.hasErrors()) {
            prepararEdicion(model, patrocinio)
            model.addAttribute("error", "Revisa los datos: el importe debe ser un número.")
            return "festivales/patrocinioForm"
        }
        val error = festivalPatrocinadorService.validarImporte(patrocinio)
        if (error != null) {
            prepararEdicion(model, patrocinio)
            model.addAttribute("error", error)
            return "festivales/patrocinioForm"
        }
        if (!festivalPatrocinadorService.modificar(patrocinio)) {
            return mostrarError(model, "No existe ese patrocinio.")
        }
        redirect.addFlashAttribute("mensaje", "Importe del patrocinio modificado correctamente.")
        return "redirect:/festivales/patrocinios"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/festivales/patrocinios/borrar/{idFestival}/{idPatrocinador}")
    fun confirmarBorrado(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idPatrocinador") idPatrocinador: String,
        model: Model
    ): String {
        val patrocinio = buscar(idFestival, idPatrocinador)
            ?: return mostrarError(model, "No existe ese patrocinio.")
        val festival = festivalPatrocinadorService.nombreFestival(patrocinio.idFestival)
        val patrocinador = festivalPatrocinadorService.nombrePatrocinador(patrocinio.idPatrocinador)
        model.addAttribute("titulo", "Borrar patrocinio")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar el patrocinio de \"$patrocinador\" en \"$festival\"?")
        model.addAttribute("detalle", "El festival y el patrocinador no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/festivales/patrocinios/borrar/${patrocinio.idFestival}/${patrocinio.idPatrocinador}")
        model.addAttribute("volver", "/festivales/patrocinios")
        return "festivales/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra la relación (solo por POST)
    @PostMapping("/festivales/patrocinios/borrar/{idFestival}/{idPatrocinador}")
    fun borrar(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idPatrocinador") idPatrocinador: String,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val idF = idFestival.toIntOrNull()
        val idP = idPatrocinador.toIntOrNull()
        if (idF == null || idP == null || !festivalPatrocinadorService.borrar(idF, idP)) {
            return mostrarError(model, "No existe ese patrocinio.")
        }
        redirect.addFlashAttribute("mensaje", "Patrocinio borrado correctamente.")
        return "redirect:/festivales/patrocinios"
    }

    // Convierte los IDs de la URL a número y busca la relación; null si no existe o no son números
    private fun buscar(idFestival: String, idPatrocinador: String): FestivalPatrocinador? {
        val idF = idFestival.toIntOrNull() ?: return null
        val idP = idPatrocinador.toIntOrNull() ?: return null
        return festivalPatrocinadorService.buscar(idF, idP)
    }

    // Alta: los <select> muestran nombres, no IDs
    private fun prepararAlta(model: Model) {
        model.addAttribute("titulo", "Nuevo patrocinio")
        model.addAttribute("modoEdicion", false)
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("patrocinadores", patrocinadorService.listar())
    }

    // Mete en el modelo el título y los nombres (no IDs) para el formulario de edición
    private fun prepararEdicion(model: Model, patrocinio: FestivalPatrocinador) {
        model.addAttribute("titulo", "Editar patrocinio")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreFestival", festivalPatrocinadorService.nombreFestival(patrocinio.idFestival))
        model.addAttribute("nombrePatrocinador", festivalPatrocinadorService.nombrePatrocinador(patrocinio.idPatrocinador))
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "festivales/error"
    }
}
