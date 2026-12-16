/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.controller

import com.mozarinhos.proyectoMusica.festivales.model.Patrocinador
import com.mozarinhos.proyectoMusica.festivales.services.PatrocinadorService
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
class PatrocinadorControlador(private val patrocinadorService: PatrocinadorService) {

    // Listado de patrocinadores
    @GetMapping("/festivales/patrocinadores")
    fun listar(model: Model): String {
        model.addAttribute("patrocinadores", patrocinadorService.listar())
        return "festivales/patrocinadores"
    }

    // Botón "Importar CSV": carga patrocinadores.csv en la tabla
    @PostMapping("/festivales/patrocinadores/importar")
    fun importar(redirect: RedirectAttributes): String {
        try {
            val total = patrocinadorService.importarCsv()
            redirect.addFlashAttribute("mensaje", "Importados $total patrocinadores desde el CSV. Se han vaciado los patrocinios de festivales y tiendas para no dejar datos huérfanos.")
        } catch (e: Exception) {
            redirect.addFlashAttribute("error", "No se pudo importar el CSV: ${e.message}")
        }
        return "redirect:/festivales/patrocinadores"
    }

    // Formulario vacío para crear un patrocinador
    @GetMapping("/festivales/patrocinadores/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("patrocinador", Patrocinador())
        prepararFormulario(model, "Nuevo patrocinador")
        return "festivales/patrocinadorForm"
    }

    // Detalle de un patrocinador (con foto y festivales que patrocina)
    @GetMapping("/festivales/patrocinadores/{id}")
    fun detalle(@PathVariable("id") id: String, model: Model): String {
        val patrocinador = id.toIntOrNull()?.let { patrocinadorService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún patrocinador con ID $id.")
        model.addAttribute("patrocinador", patrocinador)
        model.addAttribute("patrocinios", patrocinadorService.festivalesPatrocinados(patrocinador.id))
        return "festivales/patrocinadorDetalle"
    }

    // Formulario relleno para modificar un patrocinador
    @GetMapping("/festivales/patrocinadores/editar/{id}")
    fun editar(@PathVariable("id") id: String, model: Model): String {
        val patrocinador = id.toIntOrNull()?.let { patrocinadorService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún patrocinador con ID $id.")
        model.addAttribute("patrocinador", patrocinador)
        prepararFormulario(model, "Editar patrocinador")
        return "festivales/patrocinadorForm"
    }

    // Recibe el formulario (crear o modificar), valida y guarda
    @PostMapping("/festivales/patrocinadores/guardar")
    fun guardar(
        @ModelAttribute("patrocinador") patrocinador: Patrocinador,
        resultado: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val esNuevo = patrocinador.id == 0
        val titulo = if (esNuevo) "Nuevo patrocinador" else "Editar patrocinador"

        if (resultado.hasErrors()) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", "Revisa los datos: la aportación anual debe ser un número.")
            return "festivales/patrocinadorForm"
        }

        val error = patrocinadorService.validar(patrocinador)
        if (error != null) {
            prepararFormulario(model, titulo)
            model.addAttribute("error", error)
            return "festivales/patrocinadorForm"
        }

        if (!esNuevo && patrocinadorService.buscar(patrocinador.id) == null) {
            return mostrarError(model, "No existe ningún patrocinador con ID ${patrocinador.id}.")
        }

        patrocinadorService.guardar(patrocinador)
        redirect.addFlashAttribute("mensaje", if (esNuevo) "Patrocinador creado correctamente." else "Patrocinador modificado correctamente.")
        return "redirect:/festivales/patrocinadores"
    }

    // Paso 1 del borrado: página de confirmación
    @GetMapping("/festivales/patrocinadores/borrar/{id}")
    fun confirmarBorrado(@PathVariable("id") id: String, model: Model): String {
        val patrocinador = id.toIntOrNull()?.let { patrocinadorService.buscar(it) }
            ?: return mostrarError(model, "No existe ningún patrocinador con ID $id.")
        model.addAttribute("titulo", "Borrar patrocinador")
        model.addAttribute("mensaje", "¿Seguro que quieres borrar el patrocinador \"${patrocinador.nombre}\"?")
        model.addAttribute(
            "detalle",
            "También se borrarán sus ${patrocinadorService.contarPatrocinios(patrocinador.id)} patrocinio(s) (con festivales y con tiendas) para no dejar registros huérfanos."
        )
        model.addAttribute("accion", "/festivales/patrocinadores/borrar/${patrocinador.id}")
        model.addAttribute("volver", "/festivales/patrocinadores")
        return "festivales/confirmarBorrado"
    }

    // Paso 2 del borrado: se borra de verdad (solo por POST)
    @PostMapping("/festivales/patrocinadores/borrar/{id}")
    fun borrar(@PathVariable("id") id: String, model: Model, redirect: RedirectAttributes): String {
        val idNumero = id.toIntOrNull() ?: return mostrarError(model, "ID de patrocinador no válido: $id.")
        if (!patrocinadorService.borrar(idNumero)) {
            return mostrarError(model, "No existe ningún patrocinador con ID $id.")
        }
        redirect.addFlashAttribute("mensaje", "Patrocinador borrado correctamente.")
        return "redirect:/festivales/patrocinadores"
    }

    // Mete en el modelo lo que necesita el formulario: título y opciones del desplegable
    private fun prepararFormulario(model: Model, titulo: String) {
        model.addAttribute("titulo", titulo)
        model.addAttribute("sectores", patrocinadorService.sectores)
    }

    // Muestra la página de error con el mensaje indicado
    private fun mostrarError(model: Model, mensaje: String): String {
        model.addAttribute("mensajeError", mensaje)
        return "festivales/error"
    }
}
