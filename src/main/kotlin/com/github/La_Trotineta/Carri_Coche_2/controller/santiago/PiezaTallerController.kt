package com.github.La_Trotineta.Carri_Coche_2.controller.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaTaller
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.PiezaService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.PiezaTallerService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.TallerService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class PiezaTallerController(
    private val piezaTallerService: PiezaTallerService,
    private val piezaService: PiezaService,
    private val tallerService: TallerService
) {
    @GetMapping("/pieza-talleres")
    fun listarPiezasTaller(
        @RequestParam(name = "idPieza", required = false) idPieza: Int?,
        @RequestParam(name = "idTaller", required = false) idTaller: Int?,
        model: Model
    ): String {
        var valores = piezaTallerService.listar()
        if (idPieza != null) {
            valores = valores.filter { it.idPieza == idPieza }
        }
        if (idTaller != null) {
            valores = valores.filter { it.idTaller == idTaller }
        }

        model.addAttribute("listaPiezas", piezaService.listar())
        model.addAttribute("listaTalleres", tallerService.listar())
        model.addAttribute("piezaTalleres", valores)
        model.addAttribute("idPieza", idPieza)
        model.addAttribute("idTaller", idTaller)
        return "piezaTalleres/piezaTalleres"
    }

    @GetMapping("/pieza-taller/{idPieza}/{idTaller}")
    fun verPiezaTaller(
        @PathVariable idPieza: Int,
        @PathVariable idTaller: Int,
        model: Model
    ): String {
        val piezaTaller = piezaTallerService.buscar(idPieza, idTaller) ?: return "error"
        model.addAttribute("piezaTaller", piezaTaller)
        return "piezaTalleres/detallePiezaTaller"
    }

    @GetMapping("/pieza-taller/nueva")
    fun nuevaPiezaTaller(model: Model): String {
        model.addAttribute("piezaTaller", PiezaTaller(0, 0, 0))
        model.addAttribute("listaPiezas", piezaService.listar())
        model.addAttribute("listaTalleres", tallerService.listar())
        model.addAttribute("titulo", "Nueva Pieza - Taller")
        return "piezaTalleres/formPiezaTaller"
    }

    @PostMapping("/pieza-taller/guardar")
    fun guardarPiezaTaller(@ModelAttribute piezaTaller: PiezaTaller): String {
        piezaTallerService.guardar(piezaTaller)
        return "redirect:/pieza-talleres"
    }

    @GetMapping("/pieza-taller/borrar/{idPieza}/{idTaller}")
    fun borrarPiezaTaller(
        @PathVariable idPieza: Int,
        @PathVariable idTaller: Int
    ): String {
        piezaTallerService.borrar(idPieza, idTaller)
        return "redirect:/pieza-talleres"
    }
}
