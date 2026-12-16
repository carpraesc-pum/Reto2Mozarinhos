/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.controller

import com.mozarinhos.proyectoMusica.festivales.model.Festival
import com.mozarinhos.proyectoMusica.festivales.services.FestivalBandaService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalPatrocinadorService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes

// CONTROLADOR: recibe las peticiones del navegador (URLs), llama al servicio y elige qué plantilla HTML mostrar
@Controller
class FestivalControlador(
    private val festivalService: FestivalService,
    private val festivalPatrocinadorService: FestivalPatrocinadorService,
    private val festivalBandaService: FestivalBandaService
) {

    // Listado de festivales
    @GetMapping("/festivales")
    fun listar(model: Model): String {
        model.addAttribute("festivales", festivalService.listar())
        return "festivales/festivales"
    }

    // Botón "Importar CSV": carga festivales.csv en la tabla
    @PostMapping("/festivales/importar")
    fun importar(redirect: RedirectAttributes): String {
        try {
            val total = festivalService.importarCsv()
            redirect.addFlashAttribute("mensaje", "Importados $total festivales desde el CSV. Se han vaciado sus patrocinios, actuaciones y relaciones con auditorios para no dejar datos huérfanos.")
        } catch (e: Exception) {
            redirect.addFlashAttribute("error", "No se pudo importar el CSV: ${e.message}")
        }
        return "redirect:/festivales"
    }

    // Formulario vacío para crear un festival
    @GetMapping("/festivales/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("festival", Festival())
        prepararFormulario(model, "Nuevo festival")
        return "festivales/festivalForm"
    }

    // Detalle de un festival (con foto, patrocinadores y bandas)
    @GetMapping("/festivales/{id}")
    fun detalle(@PathVariable("id") id: String, model: Model): String {
        val festival = id.toIntOrNull()?.let { festivalService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún festival con ID $id.")
        model.addAttribute("festival", festival)
        model.addAttribute("patrocinios", festivalPatrocinadorService.listarPorFestival(festival.id))
        model.addAttribute("actuaciones", festivalBandaService.listarPorFestival(festival.id))
        return "festivales/festivalDetalle"
    }

    // Formulario relleno con los datos del festival para modificarlo
    @GetMapping("/festivales/editar/{id}")
    fun editar(@PathVariable("id") id: String, model: Model): String {
        val festival = id.toIntOrNull()?.let { festivalService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún festival con ID $id.")
        model.addAttribute("festival", festival)
        prepararFormulario(model, "Editar festival")
        return "festivales/festivalForm"
    }

    // Recibe el formulario (crear o modificar), valida y guarda
    @PostMapping("/festivales/guardar")
    fun guardar(
        @ModelAttribute("festival") festival: Festival,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val esNuevo = festival.id == 0
        val titulo = if (esNuevo) "Nuevo festival" else "Editar festival"

        if (resultado.hasErrors()) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", "Revisa los datos: asistentes y precio del abono deben ser números.")
            return "festivales/festivalForm"
        }

        val error = festivalService.validar(festival)
        if (error != null) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", error)
            return "festivales/festivalForm"
        }

        if (!esNuevo && festivalService.buscar(festival.id) == null) {
            return mostrarError(model, "No existe ningún festival con ID ${festival.id}.")
        }

        festivalService.guardar(festival)
        redirect.addFlashAttribute("mensaje", if (esNuevo) "Festival creado correctamente." else "Festival modificado correctamente.")
        return "redirect:/festivales"
    }

    // Paso 1: página de confirmación
    @GetMapping("/festivales/borrar/{id}")
    fun confirmarBorrado(@PathVariable("id") id: String, model: Model): String {
        val festival = id.toIntOrNull()?.let { festivalService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún festival con ID $id.")
        val (numPatrocinios, numActuaciones, numAuditorios) = festivalService.contarRelaciones(festival.id)
        model.addAttribute("titulo", "Borrar festival")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar el festival \"${festival.nombre}\"?")
        model.addAttribute(
            "detalle",
            "También se borrarán sus $numPatrocinios patrocinio(s), $numActuaciones actuación(es) y $numAuditorios relación(es) con auditorios para no dejar registros huérfanos."
        )
        model.addAttribute("accion", "/festivales/borrar/${festival.id}")
        model.addAttribute("volver", "/festivales")
        return "festivales/confirmarBorrado"
    }

    // Paso 2: borrado real (solo por POST)
    @PostMapping("/festivales/borrar/{id}")
    fun borrar(@PathVariable("id") id: String, model: Model, redirect: RedirectAttributes): String {
        val idNumero = id.toIntOrNull() ?: return mostrarError(model, "ID de festival no válido: $id.")
        if (!festivalService.borrar(idNumero)) {
            return mostrarError(model, "No existe ningún festival con ID $id.")
        }
        redirect.addFlashAttribute("mensaje", "Festival borrado correctamente.")
        return "redirect:/festivales"
    }

    // Mete en el modelo lo que necesita el formulario: título y opciones del desplegable
    private fun prepararFormulario(model: Model, titulo: String) {
        model.addAttribute("titulo", titulo)
        model.addAttribute("categorias", festivalService.categorias)
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "festivales/error"
    }
}
