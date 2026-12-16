/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.controller

import com.mozarinhos.proyectoMusica.festivales.services.FestivalBandaService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalPatrocinadorService
import com.mozarinhos.proyectoMusica.festivales.services.FestivalService
import com.mozarinhos.proyectoMusica.festivales.services.InformeFestivalesService
import com.mozarinhos.proyectoMusica.festivales.services.PatrocinadorService
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

// Panel de  gestión de Carlos: acceso al CRUD de las 4 tablas + informe PDF
@Controller
class PanelFestivalesControlador(
    private val festivalService: FestivalService,
    private val patrocinadorService: PatrocinadorService,
    private val festivalPatrocinadorService: FestivalPatrocinadorService,
    private val festivalBandaService: FestivalBandaService,
    private val informeService: InformeFestivalesService
) {

    // Página del panel: 4 tarjetas (una por tabla) con su número de registros
    @GetMapping("/festivales/panel")
    fun panel(model: Model): String {
        model.addAttribute("totalFestivales", festivalService.listar().size)
        model.addAttribute("totalPatrocinadores", patrocinadorService.listar().size)
        model.addAttribute("totalPatrocinios", festivalPatrocinadorService.listar().size)
        model.addAttribute("totalActuaciones", festivalBandaService.listar().size)
        return "festivales/panel"
    }

    // Genera el PDF y lo devuelve al navegador para verlo (inline)
    @GetMapping("/festivales/informe")
    fun informe(): ResponseEntity<ByteArray> {
        val pdf = informeService.generar()
        val cabeceras = HttpHeaders()
        cabeceras.contentType = MediaType.APPLICATION_PDF
        cabeceras.contentDisposition = ContentDisposition.inline().filename("informe_festivales.pdf").build()
        return ResponseEntity.ok().headers(cabeceras).body(pdf)
    }
}
