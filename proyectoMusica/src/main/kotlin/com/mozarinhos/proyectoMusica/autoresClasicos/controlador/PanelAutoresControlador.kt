/**
 * @author: Lucas Palermo Andreu
 * Autores_Clasicos, Auditorios, Auditorios_Autores_Clasicos, Auditorios_Festivales
 */
package com.mozarinhos.proyectoMusica.autoresClasicos.controlador

import com.mozarinhos.proyectoMusica.autoresClasicos.service.AutorService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AuditorioService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AutorAuditorioService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.AuditorioFestivalService
import com.mozarinhos.proyectoMusica.autoresClasicos.service.InformeAutoresService
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

// Panel de gestión: acceso al CRUD de las 4 tablas + informe PDF
@Controller
class PanelAutoresControlador(
    private val autorService: AutorService,
    private val auditorioService: AuditorioService,
    private val autorAuditorioService: AutorAuditorioService,
    private val auditorioFestivalService: AuditorioFestivalService,
    private val informe: InformeAutoresService
) {

    // Página del panel: una tarjeta por tabla con su número de registros
    @GetMapping("/autores/panel")
    fun panel(model: Model): String {
        model.addAttribute("totalAutor", autorService.listar().size)
        model.addAttribute("totalAuditorio", auditorioService.listar().size)
        model.addAttribute("totalAutorAuditorio", autorAuditorioService.listar().size)
        model.addAttribute("totalAuditorioFestival", auditorioFestivalService.listar().size)
        return "autores/panel"
    }

    // Genera el PDF y lo devuelve al navegador para verlo
    @GetMapping("/autores/informe")
    fun informe(): ResponseEntity<ByteArray> {
        val cabeceras = HttpHeaders()
        cabeceras.contentType = MediaType.APPLICATION_PDF
        cabeceras.contentDisposition = ContentDisposition.inline().filename("informe_autores.pdf").build()
        return ResponseEntity.ok().headers(cabeceras).body(informe.generar())
    }
}
