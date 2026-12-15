package com.github.La_Trotineta.Carri_Coche_2.controller

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorPiezaCocheDAO
import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorPiezaTallerDAO
import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfCircuito
import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfMecanicoCircuito
import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfParticipacion
import com.github.La_Trotineta.Carri_Coche_2.model.alex.PdfPiloto
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfMecanico
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfReparacion
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfReparacionTaller
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.PdfReparar
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.PdfCoche
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.PdfEscuderia
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfPieza
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfPiezaCoche
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfPiezaTaller
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PdfTaller
import com.github.La_Trotineta.Carri_Coche_2.service.PdfService
import com.github.La_Trotineta.Carri_Coche_2.service.ResumenPdf
import com.github.La_Trotineta.Carri_Coche_2.service.SeccionPdf
import com.github.La_Trotineta.Carri_Coche_2.service.alex.CircuitoService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.MecanicoCircuitoService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.ParticipacionService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.PilotoService
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.MecanicoServicio
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionServicio
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionTallerServicio
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.RepararService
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
    private val reparacionServicio: ReparacionServicio,
    private val reparacionTallerServicio: ReparacionTallerServicio,
    private val repararService: RepararService,
    private val participacionService: ParticipacionService,
    private val mecanicoCircuitoService: MecanicoCircuitoService,
    private val piezaCocheDAO: GestorPiezaCocheDAO,
    private val piezaTallerDAO: GestorPiezaTallerDAO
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
        val piezaCoches = piezaCocheDAO.listarRelaciones().map { PdfPiezaCoche(it.matricula, it.idPieza) }
        val piezaTalleres = piezaTallerDAO.listarRelaciones().map { PdfPiezaTaller(it.idTaller, it.idPieza, it.cantidad) }
        val resumen = listOf(
            ResumenPdf("Stock total de piezas", piezas.sumOf { it.stock }.toString()),
            ResumenPdf("Nº de piezas", piezas.size.toString()),
            ResumenPdf("Nº de talleres", talleres.size.toString()),
            ResumenPdf("Relaciones pieza-coche", piezaCoches.size.toString()),
            ResumenPdf("Relaciones pieza-taller", piezaTalleres.size.toString())
        )
        return responder(
            "informe_santiago.pdf", "Informe de Santiago", "Santiago Gonzalez Quijada",
            listOf(
                SeccionPdf(
                    "Piezas", listOf("Nombre", "Fabricante", "Stock", "Precio"),
                    piezas.map { listOf(it.nombre, it.fabricante, it.stock.toString(), it.precio.toString()) }
                ),
                SeccionPdf(
                    "Talleres", listOf("Nombre", "Ciudad", "Propietario", "Precio"),
                    talleres.map { listOf(it.nombre, it.ciudad, it.propietario, it.precioReparacion.toString()) }
                ),
                SeccionPdf(
                    "Pieza-Coche", listOf("Matrícula", "Id pieza"),
                    piezaCoches.map { listOf(it.matricula, it.idPieza.toString()) }
                ),
                SeccionPdf(
                    "Pieza-Taller", listOf("Id taller", "Id pieza", "Cantidad"),
                    piezaTalleres.map { listOf(it.idTaller.toString(), it.idPieza.toString(), it.cantidad.toString()) }
                )
            ),
            resumen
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
        val resumen = listOf(
            ResumenPdf("Nº de coches", coches.size.toString()),
            ResumenPdf("Potencia total (CV)", coches.sumOf { it.potencia }.toString()),
            ResumenPdf("Nº de escuderías", escuderias.size.toString()),
            ResumenPdf("Presupuesto total", escuderias.sumOf { it.presupuesto }.toString())
        )
        return responder(
            "informe_junfeng.pdf", "Informe de Junfeng", "Junfeng Wangli",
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
            ),
            resumen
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
        val reparacionTalleres = reparacionTallerServicio.listar().map {
            PdfReparacionTaller(it.id_reparacion, it.id_taller, it.cantidad)
        }
        val reparacionesMecanico = repararService.listar().map {
            PdfReparar(it.id_reparacion, it.id_mecanico, it.cantidad)
        }
        val resumen = listOf(
            ResumenPdf("Nº de mecánicos", mecanicos.size.toString()),
            ResumenPdf("Experiencia total (años)", mecanicos.sumOf { it.experiencia }.toString()),
            ResumenPdf("Nº de reparaciones", reparaciones.size.toString()),
            ResumenPdf("Coste total reparaciones", reparaciones.sumOf { it.coste_total }.toString()),
            ResumenPdf("Cantidad total reparación-taller", reparacionTalleres.sumOf { it.cantidad }.toString()),
            ResumenPdf("Cantidad total reparar", reparacionesMecanico.sumOf { it.cantidad }.toString())
        )
        return responder(
            "informe_antonio.pdf", "Informe de Antonio", "Antonio de la torre Gimenez",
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
                ),
                SeccionPdf(
                    "Reparacion-Taller", listOf("Id reparación", "Id taller", "Cantidad"),
                    reparacionTalleres.map {
                        listOf(it.id_reparacion.toString(), it.id_taller.toString(), it.cantidad.toString())
                    }
                ),
                SeccionPdf(
                    "Reparar", listOf("Id reparación", "Id mecánico", "Cantidad"),
                    reparacionesMecanico.map {
                        listOf(it.id_reparacion.toString(), it.id_mecanico.toString(), it.cantidad.toString())
                    }
                )
            ),
            resumen
        )
    }

    @GetMapping("/informe-pdf/alex")
    fun informeAlex(): ResponseEntity<InputStreamResource> {
        val circuitos = circuitoService.listar().map { PdfCircuito(it.nombre, it.pais, it.curvas, it.longitud) }
        val pilotos = pilotoService.listar().map { PdfPiloto(it.nombre, it.escuderia, it.nacionalidad, it.puntos) }
        val participaciones = participacionService.listar().map {
            PdfParticipacion(it.circuito?.nombre ?: "", it.piloto?.nombre ?: "", it.puntos_obtenidos)
        }
        val mecanicoCircuitos = mecanicoCircuitoService.listar().map {
            PdfMecanicoCircuito(it.circuito?.nombre ?: "", it.mecanico?.nombre ?: "", it.horas_trabajadas)
        }
        val resumen = listOf(
            ResumenPdf("Nº de circuitos", circuitos.size.toString()),
            ResumenPdf("Longitud total (km)", circuitos.sumOf { it.longitud }.toString()),
            ResumenPdf("Nº de pilotos", pilotos.size.toString()),
            ResumenPdf("Puntos totales", pilotos.sumOf { it.puntos }.toString()),
            ResumenPdf("Nº de participaciones", participaciones.size.toString()),
            ResumenPdf("Horas trabajadas", mecanicoCircuitos.sumOf { it.horasTrabajadas }.toString())
        )
        return responder(
            "informe_alex.pdf", "Informe de Alex", "Alexander Juan Drago",
            listOf(
                SeccionPdf(
                    "Circuitos", listOf("Nombre", "Pais", "Curvas", "Longitud"),
                    circuitos.map { listOf(it.nombre, it.pais, it.curvas.toString(), it.longitud.toString()) }
                ),
                SeccionPdf(
                    "Pilotos", listOf("Nombre", "Escuderia", "Nacionalidad", "Puntos"),
                    pilotos.map { listOf(it.nombre, it.escuderia, it.nacionalidad, it.puntos.toString()) }
                ),
                SeccionPdf(
                    "Participaciones", listOf("Circuito", "Piloto", "Puntos obtenidos"),
                    participaciones.map { listOf(it.circuito, it.piloto, it.puntosObtenidos.toString()) }
                ),
                SeccionPdf(
                    "Mecánico-Circuito", listOf("Circuito", "Mecánico", "Horas trabajadas"),
                    mecanicoCircuitos.map { listOf(it.circuito, it.mecanico, it.horasTrabajadas.toString()) }
                )
            ),
            resumen
        )
    }

    private fun responder(
        nombreArchivo: String,
        titulo: String,
        autor: String,
        secciones: List<SeccionPdf>,
        resumen: List<ResumenPdf> = emptyList()
    ): ResponseEntity<InputStreamResource> {
        val pdf = pdfService.generarInforme(titulo, autor, secciones, resumen)
        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=$nombreArchivo")
        return ResponseEntity.ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdf))
    }
}