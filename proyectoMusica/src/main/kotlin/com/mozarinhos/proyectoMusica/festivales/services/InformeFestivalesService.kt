/**
 * @author: Carlos Prada Escortell
 * Entidades: Festivales, Patrocinadores, Festivales_Patrocinadores, Festivales_Bandas
 */
package com.mozarinhos.proyectoMusica.festivales.services

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.Font
import com.lowagie.text.Image
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalBandaRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalPatrocinadorRepository
import com.mozarinhos.proyectoMusica.festivales.repository.FestivalRepository
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.awt.Font
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Genera el informe PDF (OpenPDF) cruzando las 4 tablas del panel:
// FESTIVALES +  PATROCINADORES (vía FESTIVALES_PATROCINADORES) + FESTIVALES_BANDAS.
@Service
class InformeFestivalesService(
    private val festivalRepository: FestivalRepository,
    private val festivalPatrocinadorRepository: FestivalPatrocinadorRepository,
    private val festivalBandaRepository: FestivalBandaRepository
) {

    // Colores del CSS común (tema festivales)
    private val colorCabecera = Color(200, 100, 79)      // #c8644f
    private val colorFilaPar = Color(251, 238, 234)
    private val colorFilaImpar = Color.WHITE
    private val colorTexto = Color(38, 39, 43)           // #26272b
    private val colorSuave = Color(107, 107, 112)        // #6b6b70

    private val fuenteTitulo = Font(Font.HELVETICA, 20f, Font.BOLD, colorTexto)
    private val fuenteSubtitulo = Font(Font.HELVETICA, 10f, Font.NORMAL, colorSuave)
    private val fuenteSeccion = Font(Font.HELVETICA, 13f, Font.BOLD, colorCabecera)
    private val fuenteCabecera = Font(Font.HELVETICA, 9f, Font.BOLD, Color.WHITE)
    private val fuenteCelda = Font(Font.HELVETICA, 9f, Font.NORMAL, colorTexto)
    private val fuenteResumen = Font(Font.HELVETICA, 10f, Font.BOLD, colorTexto)

    private val es = Locale.of("es", "ES")
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    // Formatea un número como dinero: 1.500,00 €
    private fun euros(valor: Double) = String.format(es, "%,.2f €", valor)

    // Construye el PDF completo y lo devuelve como bytes
    fun generar(): ByteArray {
        val festivales = festivalRepository.findAll()
        val patrocinios = festivalPatrocinadorRepository.findAllVista()
        val actuaciones = festivalBandaRepository.findAllVista()

        val salida = ByteArrayOutputStream()
        val documento = Document(PageSize.A4.rotate(), 36f, 36f, 36f, 36f)
        PdfWriter.getInstance(documento, salida)
        documento.open()

        // ---------- Cabecera: logotipo + título + autor ----------
        val cabecera = PdfPTable(floatArrayOf(1f, 6f))
        cabecera.widthPercentage = 100f

        val celdaLogo = PdfPCell()
        celdaLogo.border = Rectangle.NO_BORDER
        celdaLogo.verticalAlignment = Element.ALIGN_MIDDLE
        val bytesLogo = ClassPathResource("static/img/festivales/logo_festivales.png").inputStream.use { it.readBytes() }
        val logo = Image.getInstance(bytesLogo)
        logo.scaleToFit(64f, 64f)
        celdaLogo.addElement(logo)
        cabecera.addCell(celdaLogo)

        val celdaTitulo = PdfPCell()
        celdaTitulo.border = Rectangle.NO_BORDER
        celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE
        celdaTitulo.addElement(Paragraph("Informe de Festivales, Patrocinios y Actuaciones", fuenteTitulo))
        celdaTitulo.addElement(
            Paragraph(
                "Autor: Carlos Prada Escortell  ·  Generado el " + LocalDate.now().format(formatoFecha),
                fuenteSubtitulo
            )
        )
        cabecera.addCell(celdaTitulo)
        cabecera.spacingAfter = 16f
        documento.add(cabecera)

        // ---------- Tabla principal: información cruzada ----------
        documento.add(Paragraph("Detalle por festival", fuenteSeccion))

        val tabla = PdfPTable(floatArrayOf(3.2f, 1.8f, 1.4f, 2.6f, 2.0f, 1.6f))
        tabla.widthPercentage = 100f
        tabla.spacingBefore = 8f
        tabla.headerRows = 1
        listOf("Festival", "Ciudad", "Tipo", "Patrocinador / Banda", "Sector / Fecha", "Importe").forEach {
            tabla.addCell(celdaCabecera(it))
        }

        var fila = 0
        festivales.forEach { f ->
            val susPatrocinios = patrocinios.filter { it.idFestival == f.id }
            val susActuaciones = actuaciones.filter { it.idFestival == f.id }

            if (susPatrocinios.isEmpty() && susActuaciones.isEmpty()) {
                anadirFila(tabla, fila++, listOf(f.nombre, f.ciudad, "-", "Sin patrocinios ni actuaciones", "-", "-"))
            }
            susPatrocinios.forEach { p ->
                anadirFila(tabla, fila++, listOf(f.nombre, f.ciudad, "Patrocinio", p.nombrePatrocinador, p.sector, euros(p.importe)))
            }
            susActuaciones.forEach { a ->
                anadirFila(tabla, fila++, listOf(f.nombre, f.ciudad, "Actuación", a.nombreBanda, a.fechaFormateada, euros(a.cache)))
            }
        }
        documento.add(tabla)

        // ---------- Resumen estadístico al pie ----------
        documento.add(Paragraph(" "))
        documento.add(Paragraph("Resumen", fuenteSeccion))

        val resumen = PdfPTable(floatArrayOf(3.2f, 1.6f, 1.6f, 2f, 2f))
        resumen.widthPercentage = 100f
        resumen.spacingBefore = 8f
        resumen.headerRows = 1
        listOf("Festival", "Nº patrocinadores", "Nº bandas", "Total patrocinios", "Total cachés").forEach {
            resumen.addCell(celdaCabecera(it))
        }
        festivales.forEachIndexed { i, f ->
            val susPatrocinios = patrocinios.filter { it.idFestival == f.id }
            val susActuaciones = actuaciones.filter { it.idFestival == f.id }
            anadirFila(
                resumen, i,
                listOf(
                    f.nombre,
                    susPatrocinios.size.toString(),
                    susActuaciones.size.toString(),
                    euros(susPatrocinios.sumOf { it.importe }),
                    euros(susActuaciones.sumOf { it.cache })
                )
            )
        }
        documento.add(resumen)

        val totalPatrocinios = patrocinios.sumOf { it.importe }
        val totalCaches = actuaciones.sumOf { it.cache }
        val totales = Paragraph(
            "Total patrocinios: " + euros(totalPatrocinios) +
                "   ·   Total cachés: " + euros(totalCaches) +
                "   ·   Balance (patrocinios - cachés): " + euros(totalPatrocinios - totalCaches) +
                "   ·   Patrocinios: " + patrocinios.size + "   ·   Actuaciones: " + actuaciones.size,
            fuenteResumen
        )
        totales.spacingBefore = 10f
        documento.add(totales)

        documento.close()
        return salida.toByteArray()
    }

    // Celda de cabecera de tabla: fondo de color y letra blanca en negrita
    private fun celdaCabecera(texto: String): PdfPCell {
        val celda = PdfPCell(Phrase(texto, fuenteCabecera))
        celda.backgroundColor = colorCabecera
        celda.setPadding(6f)
        return celda
    }

    // Añade una fila a la tabla; las filas pares e impares tienen distinto color (colores alternos)
    private fun anadirFila(tabla: PdfPTable, numeroFila: Int, valores: List<String>) {
        val color = if (numeroFila % 2 == 0) colorFilaPar else colorFilaImpar
        valores.forEach { valor ->
            val celda = PdfPCell(Phrase(valor, fuenteCelda))
            celda.backgroundColor = color
            celda.setPadding(5f)
            tabla.addCell(celda)
        }
    }
}
