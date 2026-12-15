package com.github.La_Trotineta.Carri_Coche_2.controller.alex

import com.github.La_Trotineta.Carri_Coche_2.model.alex.MecanicoCircuito
import com.github.La_Trotineta.Carri_Coche_2.service.alex.CircuitoService
import com.github.La_Trotineta.Carri_Coche_2.service.alex.MecanicoCircuitoService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Alexander Juan Drago
 * Entidad: MecanicoCircuito
 */
@Controller
class MecanicoCircuitoController(
    private val mecanicoCircuitoService: MecanicoCircuitoService,
    private val circuitoService: CircuitoService
) {
    // 1. LISTAR (Filtrado por circuito y/o mecánico)
    @GetMapping("/mecanico-circuitos")
    fun listarAsignaciones(
        @RequestParam(name = "idCircuito", required = false) idCircuito: Int?,
        @RequestParam(name = "idMecanico", required = false) idMecanico: Int?,
        model: Model
    ): String {
        var valores = mecanicoCircuitoService.listar()
        if (idCircuito != null) {
            valores = valores.filter { it.id_circuito == idCircuito }
        }
        if (idMecanico != null) {
            valores = valores.filter { it.id_mecanico == idMecanico }
        }

        model.addAttribute("listaCircuitos", circuitoService.listar())
        model.addAttribute("listaMecanicos", mecanicoCircuitoService.listarMecanicos())
        model.addAttribute("asignaciones", valores)
        model.addAttribute("idCircuito", idCircuito)
        model.addAttribute("idMecanico", idMecanico)
        return "mecanicoCircuitos/mecanicoCircuitos"
    }

    // 2. DETALLE
    @GetMapping("/mecanico-circuito/{idCircuito}/{idMecanico}")
    fun verAsignacion(
        @PathVariable idCircuito: Int,
        @PathVariable idMecanico: Int,
        model: Model
    ): String {
        val asignacion = mecanicoCircuitoService.buscar(idCircuito, idMecanico) ?: return "error"
        model.addAttribute("asignacion", asignacion)
        return "mecanicoCircuitos/detalleMecanicoCircuito"
    }

    // 3. FORMULARIO NUEVA ASIGNACIÓN
    @GetMapping("/mecanico-circuito/nueva")
    fun nuevaAsignacion(model: Model): String {
        model.addAttribute("asignacion", MecanicoCircuito())
        model.addAttribute("listaCircuitos", circuitoService.listar())
        model.addAttribute("listaMecanicos", mecanicoCircuitoService.listarMecanicos())
        model.addAttribute("titulo", "Nueva Asignación Mecánico - Circuito")
        return "mecanicoCircuitos/formMecanicoCircuito"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/mecanico-circuito/guardar")
    fun guardarAsignacion(@ModelAttribute asignacion: MecanicoCircuito): String {
        mecanicoCircuitoService.guardar(asignacion)
        return "redirect:/mecanico-circuitos"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/mecanico-circuito/borrar/{idCircuito}/{idMecanico}")
    fun borrarAsignacion(
        @PathVariable idCircuito: Int,
        @PathVariable idMecanico: Int
    ): String {
        mecanicoCircuitoService.borrar(idCircuito, idMecanico)
        return "redirect:/mecanico-circuitos"
    }
}