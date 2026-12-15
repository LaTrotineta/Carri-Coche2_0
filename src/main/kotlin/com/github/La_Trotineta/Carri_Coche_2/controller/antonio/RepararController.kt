package com.github.La_Trotineta.Carri_Coche_2.controller.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparar
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.MecanicoServicio
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionServicio

import com.github.La_Trotineta.Carri_Coche_2.service.antonio.RepararService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparar
 */
@Controller
class RepararController(
    private val repararService: RepararService,
    private val reparacionServicio: ReparacionServicio,
    private val mecanicoService: MecanicoServicio
) {
    // 1. LISTAR (Filtrado por reparación y/o mecánico)
    @GetMapping("/reparar")
    fun listarReparar(
        @RequestParam(name = "idReparacion", required = false) idReparacion: Int?,
        @RequestParam(name = "idMecanico", required = false) idMecanico: Int?,
        model: Model
    ): String {
        var valores = repararService.listar()
        if (idReparacion != null) {
            valores = valores.filter { it.id_reparacion == idReparacion }
        }
        if (idMecanico != null) {
            valores = valores.filter { it.id_mecanico == idMecanico }
        }

        model.addAttribute("listaReparaciones", reparacionServicio.listar())
        model.addAttribute("listaMecanicos", mecanicoService.listar())
        model.addAttribute("reparacionesMecanico", valores)
        model.addAttribute("idReparacion", idReparacion)
        model.addAttribute("idMecanico", idMecanico)
        return "reparar/reparar"
    }

    // 2. DETALLE
    @GetMapping("/reparar/{idReparacion}/{idMecanico}")
    fun verReparar(
        @PathVariable idReparacion: Int,
        @PathVariable idMecanico: Int,
        model: Model
    ): String {
        val item = repararService.buscar(idReparacion, idMecanico) ?: return "error"
        model.addAttribute("reparar", item)
        return "reparar/detalleReparar"
    }

    // 3. FORMULARIO NUEVA RELACIÓN
    @GetMapping("/reparar/nueva")
    fun nuevaReparar(model: Model): String {
        model.addAttribute("reparar", Reparar())
        model.addAttribute("listaReparaciones", reparacionServicio.listar())
        model.addAttribute("listaMecanicos", mecanicoService.listar())
        model.addAttribute("titulo", "Nueva Asignación de Reparación")
        return "reparar/formReparar"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/reparar/guardar")
    fun guardarReparar(@ModelAttribute reparar: Reparar): String {
        repararService.guardar(reparar)
        return "redirect:/reparar"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/reparar/borrar/{idReparacion}/{idMecanico}")
    fun borrarReparar(
        @PathVariable idReparacion: Int,
        @PathVariable idMecanico: Int
    ): String {
        repararService.borrar(idReparacion, idMecanico)
        return "redirect:/reparar"
    }
}