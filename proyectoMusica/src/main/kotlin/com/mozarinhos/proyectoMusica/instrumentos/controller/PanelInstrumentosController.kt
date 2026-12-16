/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas, Tiendas_Instrumentos, Tiendas_Patrocinadores
 */
package com.mozarinhos.proyectoMusica.instrumentos.controller

import com.mozarinhos.proyectoMusica.instrumentos.service.InstrumentoService
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaService
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaInstrumentoService
import com.mozarinhos.proyectoMusica.instrumentos.service.TiendaPatrocinadorService
import com.mozarinhos.proyectoMusica.instrumentos.service.InformeInstrumentosService
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

// Panel de gestión: acceso al CRUD de las 4 tablas + informe PDF
@Controller
class PanelInstrumentosController(
    private val instrumentoService: InstrumentoService,
    private val tiendaService: TiendaService,
    private val tiendaInstrumentoService: TiendaInstrumentoService,
    private val tiendaPatrocinadorService: TiendaPatrocinadorService,
    private val informe: InformeInstrumentosService
) {

    // Página del panel: una tarjeta por tabla con su número de registros
    @GetMapping("/instrumentos/panel")
    fun panel(model: Model): String {
        model.addAttribute("totalInstrumento", instrumentoService.listar().size)
        model.addAttribute("totalTienda", tiendaService.listar().size)
        model.addAttribute("totalTiendaInstrumento", tiendaInstrumentoService.listar().size)
        model.addAttribute("totalTiendaPatrocinador", tiendaPatrocinadorService.listar().size)
        return "instrumentos/panel"
    }

    // Genera el PDF y lo devuelve al navegador para verlo
    @GetMapping("/instrumentos/informe")
    fun informe(): ResponseEntity<ByteArray> {
        val cabeceras = HttpHeaders()
        cabeceras.contentType = MediaType.APPLICATION_PDF
        cabeceras.contentDisposition = ContentDisposition.inline().filename("informe_instrumentos.pdf").build()
        return ResponseEntity.ok().headers(cabeceras).body(informe.generar())
    }
}
