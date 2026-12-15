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

    fun generarInforme(titulo: String, secciones: List<SeccionPdf>): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()
        try {
            PdfWriter.getInstance(document, out)
            document.open()

            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, Color(255, 29, 53))
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 11f, Color.DARK_GRAY)
            val fuenteSeccion = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13f, Color(27, 94, 32))
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)

            // Encabezado: logo (opcional) + título
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.2f, 4f))
            tablaCabecera.setSpacingAfter(15f)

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
            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            for (seccion in secciones) {
                if (seccion.filas.isEmpty()) continue
                document.add(Paragraph(seccion.subtitulo, fuenteSeccion))

                val tabla = PdfPTable(seccion.cabeceras.size)
                tabla.widthPercentage = 100f
                tabla.setSpacingAfter(20f)

                for (cabecera in seccion.cabeceras) {
                    val celda = PdfPCell(Phrase(cabecera, fuenteCabecera))
                    celda.backgroundColor = Color(27, 94, 32)
                    celda.horizontalAlignment = Element.ALIGN_CENTER
                    celda.setPadding(6f)
                    tabla.addCell(celda)
                }
                for (fila in seccion.filas) {
                    for (valor in fila) {
                        val celda = PdfPCell(Phrase(valor, fuenteCelda))
                        celda.setPadding(6f)
                        tabla.addCell(celda)
                    }
                }
                document.add(tabla)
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
