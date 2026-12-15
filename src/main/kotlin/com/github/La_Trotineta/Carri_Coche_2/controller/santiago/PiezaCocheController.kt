package com.github.La_Trotineta.Carri_Coche_2.controller.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaCoche
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.PiezaCocheService
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.PiezaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

@Controller
class PiezaCocheController(
    private val piezaCocheService: PiezaCocheService,
    private val piezaService: PiezaService,
    private val cocheService: CocheService
) {
    @GetMapping("/pieza-coches")
    fun listarPiezasCoche(
        @RequestParam(name = "idPieza", required = false) idPieza: Int?,
        @RequestParam(name = "matricula", required = false) matricula: String?,
        model: Model
    ): String {
        var valores = piezaCocheService.listar()
        if (idPieza != null) {
            valores = valores.filter { it.idPieza == idPieza }
        }
        if (matricula != null && matricula != "") {
            valores = valores.filter { it.matricula == matricula }
        }

        model.addAttribute("listaPiezas", piezaService.listar())
        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("piezaCoches", valores)
        model.addAttribute("idPieza", idPieza)
        model.addAttribute("matricula", matricula)
        return "piezaCoches/piezaCoches"
    }

    @GetMapping("/pieza-coche/{idPieza}/{matricula}")
    fun verPiezaCoche(
        @PathVariable idPieza: Int,
        @PathVariable matricula: String,
        model: Model
    ): String {
        val piezaCoche = piezaCocheService.buscar(idPieza, matricula) ?: return "error"
        model.addAttribute("piezaCoche", piezaCoche)
        return "piezaCoches/detallePiezaCoche"
    }

    @GetMapping("/pieza-coche/nueva")
    fun nuevaPiezaCoche(model: Model): String {
        model.addAttribute("piezaCoche", PiezaCoche(0, "", 0))
        model.addAttribute("listaPiezas", piezaService.listar())
        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("titulo", "Nueva Pieza - Coche")
        return "piezaCoches/formPiezaCoche"
    }

    @PostMapping("/pieza-coche/guardar")
    fun guardarPiezaCoche(@ModelAttribute piezaCoche: PiezaCoche): String {
        piezaCocheService.guardar(piezaCoche)
        return "redirect:/pieza-coches"
    }

    @GetMapping("/pieza-coche/borrar/{idPieza}/{matricula}")
    fun borrarPiezaCoche(
        @PathVariable idPieza: Int,
        @PathVariable matricula: String
    ): String {
        piezaCocheService.borrar(idPieza, matricula)
        return "redirect:/pieza-coches"
    }
}
