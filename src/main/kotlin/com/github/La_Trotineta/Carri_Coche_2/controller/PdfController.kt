package com.github.La_Trotineta.Carri_Coche_2.controller


import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfCircuito
import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfPiloto
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfMecanico
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfReparacion
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.PdfCoche
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.PdfEscuderia
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfPieza
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfTaller
import com.github.La_Trotineta.Carri_Coche_2.service.PdfService
import com.github.La_Trotineta.Carri_Coche_2.service.SeccionPdf
import com.github.La_Trotineta.Carri_Coche_2.service.alex.CircuitoService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.PilotoService
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.MecanicoServicio
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionServicio
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.EscuderiaService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.PiezaService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.TallerService
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import kotlin.collections.map

// ponytail: el informe vuelca todas las filas sin paginar; si una entidad crece, limitar o paginar aquí.
@Controller
class PdfController(
    private val pdfService: PdfService,
    private val piezaService: PiezaService,
    private val tallerService: TallerService,
    private val cocheService: CocheService,
    private val escuderiaService: EscuderiaService,
    private val circuitoService: CircuitoService,
    private val pilotoService: PilotoService,
    private val mecanicoServicio: MecanicoServicio,
    private val reparacionServicio: ReparacionServicio
) {

    @GetMapping("/informe-pdf/santiago")
    fun informeSantiago(): ResponseEntity<InputStreamResource> {
        val piezas = piezaService.listar().map { PdfPieza(it.nombre, it.fabricante, it.stock, it.precio) }
        val talleres = tallerService.listar().map {
            PdfTaller(
                it.nombre,
                it.ciudad,
                it.propietario,
                it.precioReparacion
            )
        }
        return responder(
            "informe_santiago.pdf", "Informe de Santiago",
            listOf(
                SeccionPdf(
                    "Piezas", listOf("Nombre", "Fabricante", "Stock", "Precio"),
                    piezas.map { listOf(it.nombre, it.fabricante, it.stock.toString(), it.precio.toString()) }
                ),
                SeccionPdf(
                    "Talleres", listOf("Nombre", "Ciudad", "Propietario", "Precio"),
                    talleres.map { listOf(it.nombre, it.ciudad, it.propietario, it.precioReparacion.toString()) }
                )
            )
        )
    }

    @GetMapping("/informe-pdf/junfeng")
    fun informeJunfeng(): ResponseEntity<InputStreamResource> {
        val coches = cocheService.listar().map { PdfCoche(it.matricula, it.modelo, it.marca, it.potencia, it.consumo) }
        val escuderias = escuderiaService.listar().map {
            PdfEscuderia(
                it.nombre,
                it.pais,
                it.anioFundacion,
                it.presupuesto
            )
        }
        return responder(
            "informe_junfeng.pdf", "Informe de Junfeng",
            listOf(
                SeccionPdf(
                    "Coches", listOf("Matricula", "Modelo", "Marca", "Potencia", "Consumo"),
                    coches.map {
                        listOf(it.matricula, it.modelo, it.marca, it.potencia.toString(), it.consumo.toString())
                    }
                ),
                SeccionPdf(
                    "Escuderias", listOf("Nombre", "Pais", "Año fundacion", "Presupuesto"),
                    escuderias.map {
                        listOf(it.nombre, it.pais, it.anioFundacion.toString(), it.presupuesto.toString())
                    }
                )
            )
        )
    }

    @GetMapping("/informe-pdf/antonio")
    fun informeAntonio(): ResponseEntity<InputStreamResource> {
        val mecanicos = mecanicoServicio.listar().map {
            PdfMecanico(
                it.nombre,
                it.especialidad,
                it.experiencia,
                it.tarifaHora
            )
        }
        val reparaciones = reparacionServicio.listar().map {
            PdfReparacion(it.matricula, it.descripcion, it.fecha_entrada, it.estado.valorCSV, it.coste_total)
        }
        return responder(
            "informe_antonio.pdf", "Informe de Antonio",
            listOf(
                SeccionPdf(
                    "Mecanicos", listOf("Nombre", "Especialidad", "Experiencia", "Tarifa/hora"),
                    mecanicos.map {
                        listOf(it.nombre, it.especialidad, it.experiencia.toString(), it.tarifaHora.toString())
                    }
                ),
                SeccionPdf(
                    "Reparaciones", listOf("Matricula", "Descripcion", "Fecha", "Estado", "Coste"),
                    reparaciones.map {
                        listOf(it.matricula, it.descripcion, it.fecha_entrada, it.estado, it.coste_total.toString())
                    }
                )
            )
        )
    }

    @GetMapping("/informe-pdf/alex")
    fun informeAlex(): ResponseEntity<InputStreamResource> {
        val circuitos = circuitoService.listar().map { PdfCircuito(it.nombre, it.pais, it.curvas, it.longitud) }
        val pilotos = pilotoService.listar().map { PdfPiloto(it.nombre, it.escuderia, it.nacionalidad, it.puntos) }
        return responder(
            "informe_alex.pdf", "Informe de Alex",
            listOf(
                SeccionPdf(
                    "Circuitos", listOf("Nombre", "Pais", "Curvas", "Longitud"),
                    circuitos.map { listOf(it.nombre, it.pais, it.curvas.toString(), it.longitud.toString()) }
                ),
                SeccionPdf(
                    "Pilotos", listOf("Nombre", "Escuderia", "Nacionalidad", "Puntos"),
                    pilotos.map { listOf(it.nombre, it.escuderia, it.nacionalidad, it.puntos.toString()) }
                )
            )
        )
    }

    private fun responder(
        nombreArchivo: String,
        titulo: String,
        secciones: List<SeccionPdf>
    ): ResponseEntity<InputStreamResource> {
        val pdf = pdfService.generarInforme(titulo, secciones)
        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=$nombreArchivo")
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdf))
    }
}
