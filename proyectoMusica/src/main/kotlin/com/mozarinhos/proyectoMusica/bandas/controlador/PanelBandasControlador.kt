/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.controlador

import com.mozarinhos.proyectoMusica.bandas.servicio.BandaServicio
import com.mozarinhos.proyectoMusica.bandas.servicio.EscenarioServicio
import com.mozarinhos.proyectoMusica.bandas.servicio.BandaEscenarioServicio
import com.mozarinhos.proyectoMusica.bandas.servicio.InstrumentoBandaServicio
import com.mozarinhos.proyectoMusica.bandas.servicio.InformeBandasServicio
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

// Panel de gestión: acceso al CRUD de las 4 tablas + informe PDF
@Controller
class PanelBandasControlador(
    private val bandaServicio: BandaServicio,
    private val escenarioServicio: EscenarioServicio,
    private val bandaEscenarioServicio: BandaEscenarioServicio,
    private val instrumentoBandaServicio: InstrumentoBandaServicio,
    private val informe: InformeBandasServicio
) {

    // Página del panel: una tarjeta por tabla con su número de registros
    @GetMapping("/bandas/panel")
    fun panel(model: Model): String {
        model.addAttribute("totalBanda", bandaServicio.listar().size)
        model.addAttribute("totalEscenario", escenarioServicio.listar().size)
        model.addAttribute("totalBandaEscenario", bandaEscenarioServicio.listar().size)
        model.addAttribute("totalInstrumentoBanda", instrumentoBandaServicio.listar().size)
        return "bandas/panel"
    }

    // Genera el PDF y lo devuelve al navegador para verlo
    @GetMapping("/bandas/informe")
    fun informe(): ResponseEntity<ByteArray> {
        val cabeceras = HttpHeaders()
        cabeceras.contentType = MediaType.APPLICATION_PDF
        cabeceras.contentDisposition = ContentDisposition.inline().filename("informe_bandas.pdf").build()
        return ResponseEntity.ok().headers(cabeceras).body(informe.generar())
    }
}
