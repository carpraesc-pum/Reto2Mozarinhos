/**
 * @author: Fabio Zamudio Grimaldo
 * Bandas, Escenarios, Bandas_Escenarios, Instrumentos_Banda
 */
package com.mozarinhos.proyectoMusica.bandas.servicio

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
import com.mozarinhos.proyectoMusica.bandas.repositorio.BandaEscenarioRepositorio
import com.mozarinhos.proyectoMusica.bandas.repositorio.InstrumentoBandaRepositorio
import com.mozarinhos.proyectoMusica.bandas.repositorio.BandaRepositorio
import com.mozarinhos.proyectoMusica.bandas.repositorio.EscenarioRepositorio
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Genera el informe PDF (OpenPDF) cruzando las 4 tablas del panel:
// cada fila de las dos intermedias muestra los nombres reales sacados con JOIN de las tablas relacionadas.
@Service
class InformeBandasServicio(
    private val bandaEscenarioRepositorio: BandaEscenarioRepositorio,
    private val instrumentoBandaRepositorio: InstrumentoBandaRepositorio,
    private val bandaRepositorio: BandaRepositorio,
    private val escenarioRepositorio: EscenarioRepositorio
) {

    // Colores del CSS común (tema de la sección)
    private val colorCabecera = Color(176, 138, 62)
    private val colorFilaPar = Color(247, 240, 224)
    private val colorFilaImpar = Color.WHITE
    private val colorTexto = Color(38, 39, 43)
    private val colorSuave = Color(107, 107, 112)

    private val fuenteTitulo = Font(Font.HELVETICA, 20f, Font.BOLD, colorTexto)
    private val fuenteSubtitulo = Font(Font.HELVETICA, 10f, Font.NORMAL, colorSuave)
    private val fuenteSeccion = Font(Font.HELVETICA, 13f, Font.BOLD, colorCabecera)
    private val fuenteCabecera = Font(Font.HELVETICA, 9f, Font.BOLD, Color.WHITE)
    private val fuenteCelda = Font(Font.HELVETICA, 9f, Font.NORMAL, colorTexto)
    private val fuenteResumen = Font(Font.HELVETICA, 10f, Font.BOLD, colorTexto)

    private val es = Locale.of("es", "ES")

    // Formatea un número con 2 decimales al estilo español: 1.500,00
    private fun numero(valor: Double): String = String.format(es, "%,.2f", valor)
    private fun numero(valor: Int): String = valor.toString()

    // Construye el PDF completo y lo devuelve como bytes
    fun generar(): ByteArray {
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
        val bytesLogo = ClassPathResource("static/img/bandas/logo_bandas.png").inputStream.use { it.readBytes() }
        val logo = Image.getInstance(bytesLogo)
        logo.scaleToFit(64f, 64f)
        celdaLogo.addElement(logo)
        cabecera.addCell(celdaLogo)
        val celdaTitulo = PdfPCell()
        celdaTitulo.border = Rectangle.NO_BORDER
        celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE
        celdaTitulo.addElement(Paragraph("Informe de Bandas, Escenarios e Instrumentos", fuenteTitulo))
        celdaTitulo.addElement(Paragraph("Autor: Fabio Zamudio Grimaldo  ·  Generado el " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuenteSubtitulo))
        cabecera.addCell(celdaTitulo)
        cabecera.setSpacingAfter(16f)
        documento.add(cabecera)

        // ---------- Tabla con la información cruzada ----------
        documento.add(Paragraph("Relaciones", fuenteSeccion))
        val tabla = PdfPTable(floatArrayOf(2.2f, 2.6f, 2.6f, 4f))
        tabla.widthPercentage = 100f
        tabla.setSpacingBefore(8f)
        tabla.headerRows = 1
        listOf("Relación", "Registro 1", "Registro 2", "Datos de la relación").forEach { tabla.addCell(celdaCabecera(it)) }
        var fila = 0
        bandaEscenarioRepositorio.findAllVista().forEach {
            anadirFila(tabla, fila++, listOf("Banda en escenario", it.nombreBanda, it.nombreEscenario, "Entradas vendidas: " + numero(it.entradas)))
        }
        instrumentoBandaRepositorio.findAllVista().forEach {
            anadirFila(tabla, fila++, listOf("Instrumento de banda", it.nombreBanda, it.nombreInstrumento, "Músico: " + it.musico))
        }
        if (fila == 0) anadirFila(tabla, 0, listOf("-", "Sin relaciones registradas", "-", "-"))
        documento.add(tabla)

        // ---------- Resumen estadístico al pie ----------
        documento.add(Paragraph(" "))
        documento.add(Paragraph("Resumen", fuenteSeccion))
        documento.add(Paragraph("Bandas: " + bandaRepositorio.findAll().size + " registros", fuenteResumen))
        documento.add(Paragraph("Escenarios: " + escenarioRepositorio.findAll().size + " registros", fuenteResumen))
        val listaBandaEscenario = bandaEscenarioRepositorio.findAllVista()
        documento.add(Paragraph("Banda en escenario: " + listaBandaEscenario.size + " relaciones" + " · Total entradas vendidas: " + numero(listaBandaEscenario.sumOf { it.entradas }), fuenteResumen))
        val listaInstrumentoBanda = instrumentoBandaRepositorio.findAllVista()
        documento.add(Paragraph("Instrumento de banda: " + listaInstrumentoBanda.size + " relaciones", fuenteResumen))

        documento.close()
        return salida.toByteArray()
    }

    // Celda de cabecera: fondo de color y letra blanca en negrita
    private fun celdaCabecera(texto: String): PdfPCell {
        val celda = PdfPCell(Phrase(texto, fuenteCabecera))
        celda.backgroundColor = colorCabecera
        celda.setPadding(6f)
        return celda
    }

    // Añade una fila; las filas pares e impares tienen distinto color (colores alternos)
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
