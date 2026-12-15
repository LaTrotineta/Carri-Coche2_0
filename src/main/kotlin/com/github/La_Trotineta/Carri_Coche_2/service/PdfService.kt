package com.github.La_Trotineta.Carri_Coche_2.service

import com.lowagie.text.Document
import com.lowagie.text.Element
import com.lowagie.text.FontFactory
import com.lowagie.text.Image
import com.lowagie.text.PageSize
import com.lowagie.text.Paragraph
import com.lowagie.text.Phrase
import com.lowagie.text.Rectangle
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@Service
class PdfService {

    fun generarInforme(
        titulo: String,
        autor: String,
        secciones: List<SeccionPdf>,
        resumen: List<ResumenPdf> = emptyList()
    ): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()
        try {
            PdfWriter.getInstance(document, out)
            document.open()

            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, Color(255, 29, 53))
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 11f, Color.DARK_GRAY)
            val fuenteAutor = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10f, Color.DARK_GRAY)
            val fuenteSeccion = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13f, Color(27, 94, 32))
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)
            val fuenteResumen = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, Color.BLACK)

            // Encabezado: logo (opcional) + título
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.2f, 4f))
            tablaCabecera.setSpacingAfter(18f)

            val celdaImagen = PdfPCell()
            celdaImagen.border = Rectangle.NO_BORDER
            celdaImagen.verticalAlignment = Element.ALIGN_MIDDLE
            celdaImagen.horizontalAlignment = Element.ALIGN_LEFT
            try {
                val logo = Image.getInstance(ClassPathResource("static/img/motor.jpg").inputStream.readAllBytes())
                logo.scaleToFit(70f, 70f)
                celdaImagen.addElement(logo)
            } catch (_: Exception) {
                // Sin logo disponible: celda vacía
            }
            tablaCabecera.addCell(celdaImagen)

            val celdaTitulo = PdfPCell()
            celdaTitulo.border = Rectangle.NO_BORDER
            celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE
            celdaTitulo.addElement(Paragraph(titulo, fuenteTitulo))
            celdaTitulo.addElement(Paragraph("La Tritoneta - Informe de entidades", fuenteSubtitulo))
            celdaTitulo.addElement(Paragraph("Autor: $autor", fuenteAutor))
            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            for (seccion in secciones) {
                if (seccion.filas.isEmpty()) continue
                val tituloSeccion = Paragraph(seccion.subtitulo, fuenteSeccion).apply {
                    spacingBefore = 6f
                    spacingAfter = 10f
                }
                document.add(tituloSeccion)

                val tabla = PdfPTable(seccion.cabeceras.size)
                tabla.widthPercentage = 100f
                tabla.setSpacingBefore(4f)
                tabla.setSpacingAfter(20f)

                for (cabecera in seccion.cabeceras) {
                    val celda = PdfPCell(Phrase(cabecera, fuenteCabecera))
                    celda.backgroundColor = Color(27, 94, 32)
                    celda.horizontalAlignment = Element.ALIGN_CENTER
                    celda.setPadding(6f)
                    tabla.addCell(celda)
                }
                seccion.filas.forEachIndexed { i, fila ->
                    val colorFondo = if (i % 2 == 1) Color(240, 240, 240) else null
                    for (valor in fila) {
                        val celda = PdfPCell(Phrase(valor, fuenteCelda))
                        celda.setPadding(6f)
                        colorFondo?.let { celda.backgroundColor = it }
                        tabla.addCell(celda)
                    }
                }
                document.add(tabla)
            }

            if (resumen.isNotEmpty()) {
                val tituloResumen = Paragraph("Resumen", fuenteSeccion).apply {
                    spacingBefore = 6f
                    spacingAfter = 10f
                }
                document.add(tituloResumen)

                val tablaResumen = PdfPTable(2)
                tablaResumen.widthPercentage = 100f
                tablaResumen.setSpacingBefore(4f)
                tablaResumen.setSpacingAfter(20f)

                for (cabecera in listOf("Concepto", "Valor")) {
                    val celda = PdfPCell(Phrase(cabecera, fuenteCabecera))
                    celda.backgroundColor = Color(27, 94, 32)
                    celda.horizontalAlignment = Element.ALIGN_CENTER
                    celda.setPadding(6f)
                    tablaResumen.addCell(celda)
                }
                resumen.forEachIndexed { i, r ->
                    val colorFondo = if (i % 2 == 1) Color(240, 240, 240) else null
                    val celdaConcepto = PdfPCell(Phrase(r.concepto, fuenteResumen))
                    celdaConcepto.setPadding(6f)
                    colorFondo?.let { celdaConcepto.backgroundColor = it }
                    tablaResumen.addCell(celdaConcepto)

                    val celdaValor = PdfPCell(Phrase(r.valor, fuenteResumen))
                    celdaValor.setPadding(6f)
                    celdaValor.horizontalAlignment = Element.ALIGN_RIGHT
                    colorFondo?.let { celdaValor.backgroundColor = it }
                    tablaResumen.addCell(celdaValor)
                }
                document.add(tablaResumen)
            }

            document.close()
        } catch (e: Exception) {
            throw RuntimeException("Error generando el PDF", e)
        }
        return ByteArrayInputStream(out.toByteArray())
    }
}

/**
 * Sección genérica de un informe: subtítulo + cabeceras + filas de texto.
 */
data class SeccionPdf(
    val subtitulo: String,
    val cabeceras: List<String>,
    val filas: List<List<String>>
)

data class ResumenPdf(
    val concepto: String,
    val valor: String
)
