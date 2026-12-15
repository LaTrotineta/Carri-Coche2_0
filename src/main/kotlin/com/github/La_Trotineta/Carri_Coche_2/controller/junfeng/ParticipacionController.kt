package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Participacion
import com.github.La_Trotineta.Carri_Coche_2.service.alex.CircuitoService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.ParticipacionService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.PilotoService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Alexander Juan Drago
 * Entidad: Participacion
 */
@Controller
class ParticipacionController(
    private val participacionService: ParticipacionService,
    private val circuitoService: CircuitoService,
    private val pilotoService: PilotoService
) {
    // 1. LISTAR (Filtrado por circuito y/o piloto)
    @GetMapping("/participaciones")
    fun listarParticipaciones(
        @RequestParam(name = "idCircuito", required = false) idCircuito: Int?,
        @RequestParam(name = "idPiloto", required = false) idPiloto: Int?,
        model: Model
    ): String {
        var valores = participacionService.listar()
        if (idCircuito != null) {
            valores = valores.filter { it.id_circuito == idCircuito }
        }
        if (idPiloto != null) {
            valores = valores.filter { it.id_piloto == idPiloto }
        }

        model.addAttribute("listaCircuitos", circuitoService.listar())
        model.addAttribute("listaPilotos", pilotoService.listar())
        model.addAttribute("participaciones", valores)
        model.addAttribute("idCircuito", idCircuito)
        model.addAttribute("idPiloto", idPiloto)
        return "participaciones/participaciones"
    }

    // 2. DETALLE
    @GetMapping("/participacion/{idCircuito}/{idPiloto}")
    fun verParticipacion(
        @PathVariable idCircuito: Int,
        @PathVariable idPiloto: Int,
        model: Model
    ): String {
        val participacion = participacionService.buscar(idCircuito, idPiloto) ?: return "error"
        model.addAttribute("participacion", participacion)
        return "participaciones/detalleParticipacion"
    }

    // 3. FORMULARIO NUEVA PARTICIPACIÓN
    @GetMapping("/participacion/nueva")
    fun nuevaParticipacion(model: Model): String {
        model.addAttribute("participacion", Participacion())
        model.addAttribute("listaCircuitos", circuitoService.listar())
        model.addAttribute("listaPilotos", pilotoService.listar())
        model.addAttribute("titulo", "Nueva Participación")
        return "participaciones/formParticipacion"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/participacion/guardar")
    fun guardarParticipacion(@ModelAttribute participacion: Participacion): String {
        participacionService.guardar(participacion)
        return "redirect:/participaciones"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/participacion/borrar/{idCircuito}/{idPiloto}")
    fun borrarParticipacion(
        @PathVariable idCircuito: Int,
        @PathVariable idPiloto: Int
    ): String {
        participacionService.borrar(idCircuito, idPiloto)
        return "redirect:/participaciones"
    }
}