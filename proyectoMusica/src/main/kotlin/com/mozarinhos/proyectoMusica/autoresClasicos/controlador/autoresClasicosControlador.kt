package com.mozarinhos.proyectoMusica.autoresClasicos.controlador




import com.mozarinhos.proyectoMusica.autoresClasicos.model.autoresClasicosModel
import com.mozarinhos.proyectoMusica.autoresClasicos.service.autoresClasicosService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import org.springframework.web.servlet.mvc.support.RedirectAttributes


@Controller
@RequestMapping("/autores")
class autoresClasicosControler(
    private val service: autoresClasicosService
) {

    // 1. LISTADO PRINCIPAL DE AUTORES
    @GetMapping
    fun listar(
        @RequestParam(required = false) q: String?,
        model: Model
    ): String {
        model.addAttribute("autores", service.listar(q))
        model.addAttribute("q", q ?: "")
        return "autores/lista"
    }

    // 2. FICHA DE DETALLE DEL AUTOR + SUS AUDITORIOS (auditorios_autores_clasicos)
    @GetMapping("/{id}")
    fun detalle(
        @PathVariable id: Int,
        model: Model,
        redirectAttributes: RedirectAttributes
    ): String {
        val autor = service.buscarPorId(id)
        if (autor == null) {
            redirectAttributes.addFlashAttribute("error", "No se ha encontrado ningún autor con el ID $id.")
            return "redirect:/autores"
        }
        model.addAttribute("autor", autor)
        model.addAttribute("conciertos", service.listarConciertosDeAutor(id))
        model.addAttribute("auditoriosDisponibles", service.listarAuditorios())
        return "autores/detalle"
    }

    // 3. ASIGNAR UN AUDITORIO A UN AUTOR
    @PostMapping("/{id}/asignar-auditorio")
    fun asignarAuditorio(
        @PathVariable id: Int,
        @RequestParam idAuditorio: Int,
        @RequestParam obraInterpretada: String,
        redirectAttributes: RedirectAttributes
    ): String {
        try {
            service.vincularAutorAuditorio(id, idAuditorio, obraInterpretada)
            redirectAttributes.addFlashAttribute("exito", "Auditorio asignado correctamente al autor.")
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", e.message)
        }
        return "redirect:/autores/$id"
    }

    // 4. QUITAR UN AUDITORIO DE UN AUTOR
    @PostMapping("/{id}/quitar-auditorio/{idAuditorio}")
    fun quitarAuditorio(
        @PathVariable id: Int,
        @PathVariable idAuditorio: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        if (service.desvincularAutorAuditorio(id, idAuditorio)) {
            redirectAttributes.addFlashAttribute("exito", "Relación con el auditorio eliminada.")
        } else {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar la relación.")
        }
        return "redirect:/autores/$id"
    }

    // 5. FORMULARIO NUEVO AUTOR
    @GetMapping("/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("autor", autoresClasicosModel())
        model.addAttribute("esEdicion", false)
        return "autores/formulario"
    }

    // 6. FORMULARIO EDITAR AUTOR
    @GetMapping("/editar/{id}")
    fun editar(
        @PathVariable id: Int,
        model: Model,
        redirectAttributes: RedirectAttributes
    ): String {
        val autor = service.buscarPorId(id)
        if (autor == null) {
            redirectAttributes.addFlashAttribute("error", "No se ha encontrado ningún autor con el ID $id.")
            return "redirect:/autores"
        }
        model.addAttribute("autor", autor)
        model.addAttribute("esEdicion", true)
        return "autores/formulario"
    }

    // 7. GUARDAR (CREAR / EDITAR)
    @PostMapping("/guardar")
    fun guardar(
        @ModelAttribute("autor") autor: autoresClasicosModel,
        model: Model,
        redirectAttributes: RedirectAttributes
    ): String {
        val esEdicion = autor.id != null
        return try {
            if (service.guardar(autor)) {
                val msg = if (esEdicion) "Autor '${autor.nombre}' actualizado correctamente."
                else "Autor '${autor.nombre}' añadido correctamente."
                redirectAttributes.addFlashAttribute("exito", msg)
            } else {
                redirectAttributes.addFlashAttribute("error", "No se pudo guardar el registro en SQLite.")
            }
            "redirect:/autores"
        } catch (e: IllegalArgumentException) {
            model.addAttribute("error", e.message)
            model.addAttribute("esEdicion", esEdicion)
            "autores/formulario"
        }
    }

    // 8. ELIMINAR AUTOR
    @PostMapping("/eliminar/{id}")
    fun eliminar(
        @PathVariable id: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        val autor = service.buscarPorId(id)
        if (autor != null && service.eliminar(id)) {
            redirectAttributes.addFlashAttribute("exito", "El autor '${autor.nombre}' y sus conciertos asociados han sido eliminados.")
        } else {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el autor con ID $id.")
        }
        return "redirect:/autores"
    }

    // 9. IMPORTAR CSV
    @PostMapping("/importar")
    fun importar(
        @RequestParam("archivoCsv") archivoCsv: MultipartFile,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            val total = service.importarCsv(archivoCsv)
            redirectAttributes.addFlashAttribute("exito", "Importación finalizada. Se han cargado $total autores en SQLite.")
            "redirect:/autores"
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", "Error al importar CSV: ${e.message}")
            "redirect:/autores"
        }
    }

    // =========================================================
    // 10. GESTIÓN DE AUDITORIOS <-> FESTIVALES (auditorios_festivales)
    // =========================================================

    @GetMapping("/auditorios-festivales")
    fun gestionarAuditoriosFestivales(model: Model): String {
        model.addAttribute("relaciones", service.listarAuditoriosFestivales())
        model.addAttribute("festivales", service.listarFestivales())
        model.addAttribute("auditorios", service.listarAuditorios())
        return "autores/relaciones"
    }

    @PostMapping("/auditorios-festivales/asignar")
    fun asignarAuditorioFestival(
        @RequestParam idFestival: Int,
        @RequestParam idAuditorio: Int,
        @RequestParam conciertosFestivalAditorio: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        try {
            service.vincularAuditorioFestival(idFestival, idAuditorio, conciertosFestivalAditorio)
            redirectAttributes.addFlashAttribute("exito", "Auditorio vinculado al festival correctamente.")
        } catch (e: Exception) {
            redirectAttributes.addFlashAttribute("error", e.message)
        }
        return "redirect:/autores/auditorios-festivales"
    }

    @PostMapping("/auditorios-festivales/eliminar")
    fun eliminarAuditorioFestival(
        @RequestParam idFestival: Int,
        @RequestParam idAuditorio: Int,
        redirectAttributes: RedirectAttributes
    ): String {
        if (service.desvincularAuditorioFestival(idFestival, idAuditorio)) {
            redirectAttributes.addFlashAttribute("exito", "Vínculo entre auditorio y festival eliminado.")
        } else {
            redirectAttributes.addFlashAttribute("error", "No se pudo eliminar el vínculo.")
        }
        return "redirect:/autores/auditorios-festivales"
    }
}