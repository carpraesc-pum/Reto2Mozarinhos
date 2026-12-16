/**
 * @author: Lucia Troncho Ortí
 * Instrumentos, Tiendas
 */
package com.mozarinhos.proyectoMusica.instrumentos.service

import com.lowagie.text.*
import com.lowagie.text.pdf.*
import com.mozarinhos.proyectoMusica.instrumentos.model.Venta
import com.mozarinhos.proyectoMusica.instrumentos.repository.VentaRepository
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayOutputStream

@Service
class VentaService(private val repository: VentaRepository) {
    fun listar() = repository.listar()
    fun buscar(i: Int, t: Int) = repository.buscar(i, t)
    fun crear(v: Venta) = repository.crear(v)
    fun actualizar(v: Venta) = repository.actualizar(v)
    fun borrar(i: Int, t: Int) = repository.borrar(i, t)

    fun informe(): ByteArray {
        val salida = ByteArrayOutputStream()
        val doc = Document(PageSize.A4)
        PdfWriter.getInstance(doc, salida)
        doc.open()
        doc.add(Paragraph("Ventas de instrumentos por tienda", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f)))
        doc.add(Paragraph("Autora: Lucia Troncho Ortí"))

        val tabla = PdfPTable(5)
        tabla.widthPercentage = 100f
        tabla.setSpacingBefore(15f)
        fun celda(texto: String, fondo: Color) = tabla.addCell(PdfPCell(Phrase(texto)).apply {
            backgroundColor = fondo
            setPadding(5f)
        })
        listOf("Tienda", "Ciudad", "Instrumento", "Familia", "Unidades")
            .forEach { celda(it, Color(242, 184, 75)) }
        val ventas = listar()
        ventas.forEachIndexed { n, v ->
            val fondo = if (n % 2 == 0) Color.WHITE else Color(238, 232, 248)
            listOf(v.tienda, v.ciudad, v.instrumento, v.familia, v.cantidad.toString())
                .forEach { celda(it, fondo) }
        }
        doc.add(tabla)
        doc.add(Paragraph("Total de unidades vendidas: ${ventas.sumOf { it.cantidad }}"))
        doc.close()
        return salida.toByteArray()
    }
}
