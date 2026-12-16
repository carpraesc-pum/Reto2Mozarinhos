/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.controller

import com.mozarinhos.proyectoMusica.festivales.model.FestivalBanda
import com.mozarinhos.proyectoMusica.festivales.services.FestivalBandaService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CRUD de la intermedia nueva FESTIVALES_BANDAS (relación con la tabla BANDAS de Fabio)
@Controller
class FestivalBandaControlador(
    private val festivalBandaService: FestivalBandaService,
    private val festivalService: FestivalService
) {

    // Listado de actuaciones (JOIN con nombres de festival y banda )
    @GetMapping("/festivales/actuaciones")
    fun listar(model: Model): String {
        model.addAttribute("actuaciones", festivalBandaService.listar())
        return "festivales/actuaciones"
    }

    // Formulario de alta con los <select> de festival y banda
    @GetMapping("/festivales/actuaciones/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("actuacion", FestivalBanda())
        prepararAlta(model)
        return "festivales/actuacionForm"
    }

    // Recibe el alta, valida (que existan, fecha correcta, no repetida) y guarda
    @PostMapping("/festivales/actuaciones/guardar")
    fun guardar(
        @ModelAttribute("actuacion") actuacion: FestivalBanda,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        if (resultado.hasErrors()) {
            prepararAlta(model)
            model.addAttribute("error", "Revisa los datos: el caché debe ser un número.")
            return "festivales/actuacionForm"
        }
        val error = festivalBandaService.validarAlta(actuacion)
        if (error != null) {
            prepararAlta(model)
            model.addAttribute("error", error)
            return "festivales/actuacionForm"
        }
        festivalBandaService.crear(actuacion)
        redirect.addFlashAttribute("mensaje", "Actuación añadida correctamente.")
        return "redirect:/festivales/actuaciones"
    }

    // Formulario de edición: solo se pueden cambiar la fecha y el caché
    @GetMapping("/festivales/actuaciones/editar/{idFestival}/{idBanda}")
    fun editar(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idBanda") idBanda: String,
        model: Model
    ): String {
        val actuacion = buscar(idFestival, idBanda)
            ?: return mostrarError(model, "No existe esa actuación.")
        model.addAttribute("actuacion", actuacion)
        prepararEdicion(model, actuacion)
        return "festivales/actuacionForm"
    }

    // Solo cambian la fecha y el caché; los IDs van ocultos y no se modifican
    @PostMapping("/festivales/actuaciones/actualizar")
    fun actualizar(
        @ModelAttribute("actuacion") actuacion: FestivalBanda,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        if (resultado.hasErrors()) {
            prepararEdicion(model, actuacion)
            model.addAttribute("error", "Revisa los datos: el caché debe ser un número.")
            return "festivales/actuacionForm"
        }
        val error = festivalBandaService.validarDatos(actuacion)
        if (error != null) {
            prepararEdicion(model, actuacion)
            model.addAttribute("error", error)
            return "festivales/actuacionForm"
        }
        if (!festivalBandaService.modificar(actuacion)) {
            return mostrarError(model, "No existe esa actuación.")
        }
        redirect.addFlashAttribute("mensaje", "Actuación modificada correctamente.")
        return "redirect:/festivales/actuaciones"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/festivales/actuaciones/borrar/{idFestival}/{idBanda}")
    fun confirmarBorrado(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idBanda") idBanda: String,
        model: Model
    ): String {
        val actuacion = buscar(idFestival, idBanda)
            ?: return mostrarError(model, "No existe esa actuación.")
        val festival = festivalBandaService.nombreFestival(actuacion.idFestival)
        val banda = festivalBandaService.nombreBanda(actuacion.idBanda)
        model.addAttribute("titulo", "Borrar actuación")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar la actuación de \"$banda\" en \"$festival\"?")
        model.addAttribute("detalle", "El festival y la banda no se borran, solo la relación entre ellos.")
        model.addAttribute("accion", "/festivales/actuaciones/borrar/${actuacion.idFestival}/${actuacion.idBanda}")
        model.addAttribute("volver", "/festivales/actuaciones")
        return "festivales/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra la relación (solo por POST)
    @PostMapping("/festivales/actuaciones/borrar/{idFestival}/{idBanda}")
    fun borrar(
        @PathVariable("idFestival") idFestival: String,
        @PathVariable("idBanda") idBanda: String,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val idF = idFestival.toIntOrNull()
        val idB = idBanda.toIntOrNull()
        if (idF == null || idB == null || !festivalBandaService.borrar(idF, idB)) {
            return mostrarError(model, "No existe esa actuación.")
        }
        redirect.addFlashAttribute("mensaje", "Actuación borrada correctamente.")
        return "redirect:/festivales/actuaciones"
    }

    // Convierte los IDs de la URL a número y busca la relación; null si no existe o no son números
    private fun buscar(idFestival: String, idBanda: String): FestivalBanda? {
        val idF = idFestival.toIntOrNull() ?: return null
        val idB = idBanda.toIntOrNull() ?: return null
        return festivalBandaService.buscar(idF, idB)
    }

    // Mete en el modelo el título y las listas para los <select> del formulario de alta
    private fun prepararAlta(model: Model) {
        model.addAttribute("titulo", "Nueva actuación")
        model.addAttribute("modoEdicion", false)
        model.addAttribute("festivales", festivalService.listar())
        model.addAttribute("bandas", festivalBandaService.bandas())
    }

    // Mete en el modelo el título y los nombres (no IDs) para el formulario de edición
    private fun prepararEdicion(model: Model, actuacion: FestivalBanda) {
        model.addAttribute("titulo", "Editar actuación")
        model.addAttribute("modoEdicion", true)
        model.addAttribute("nombreFestival", festivalBandaService.nombreFestival(actuacion.idFestival))
        model.addAttribute("nombreBanda", festivalBandaService.nombreBanda(actuacion.idBanda))
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "festivales/error"
    }
}
