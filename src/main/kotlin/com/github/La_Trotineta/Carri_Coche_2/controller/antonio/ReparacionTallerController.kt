package com.github.La_Trotineta.Carri_Coche_2.controller.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.ReparacionTaller
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionTallerServicio
import com.github.La_Trotineta.Carri_Coche_2.service.santiago.TallerService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Antonio de la torre Gimenez
 * Entidad: ReparacionTaller
 */
@Controller
class ReparacionTallerController(
    private val reparacionTallerServicio: ReparacionTallerServicio,
    private val tallerService: TallerService
) {
    @GetMapping("/reparacion-talleres")
    fun listarAsignaciones(
        @RequestParam(name = "idReparacion", required = false) idReparacion: Int?,
        @RequestParam(name = "idTaller", required = false) idTaller: Int?,
        model: Model
    ): String {
        var valores = reparacionTallerServicio.listar()
        if (idReparacion != null && idReparacion > 0) {
            valores = valores.filter { it.id_reparacion == idReparacion }
        }
        if (idTaller != null && idTaller > 0) {
            valores = valores.filter { it.id_taller == idTaller }
        }

        model.addAttribute("listaReparaciones", reparacionTallerServicio.listarReparaciones())
        model.addAttribute("listaTalleres", tallerService.listar())
        model.addAttribute("asignaciones", valores)
        model.addAttribute("idReparacion", idReparacion)
        model.addAttribute("idTaller", idTaller)
        return "reparacionTaller/reparacionTalleres"
    }

    @GetMapping("/reparacion-taller/{idReparacion}/{idTaller}")
    fun verAsignacion(
        @PathVariable idReparacion: Int,
        @PathVariable idTaller: Int,
        model: Model
    ): String {
        val asignacion = reparacionTallerServicio.buscar(idReparacion, idTaller) ?: return "error"
        model.addAttribute("asignacion", asignacion)
        return "reparacionTaller/detalleReparacionTaller"
    }

    @GetMapping("/reparacion-taller/nueva")
    fun nuevaAsignacion(model: Model): String {
        val reparaciones = reparacionTallerServicio.listarReparaciones()
        val talleres = tallerService.listar()
        model.addAttribute(
            "asignacion",
            ReparacionTaller(
                id_reparacion = reparaciones.firstOrNull()?.id_reparacion ?: 0,
                id_taller = talleres.firstOrNull()?.id_taller ?: 0,
                cantidad = 1
            )
        )
        model.addAttribute("listaReparaciones", reparaciones)
        model.addAttribute("listaTalleres", talleres)
        model.addAttribute("titulo", "Nueva Asignación Reparación - Taller")
        return "reparacionTaller/formReparacionTaller"
    }

    @PostMapping("/reparacion-taller/guardar")
    fun guardarAsignacion(@ModelAttribute asignacion: ReparacionTaller): String {
        if (asignacion.id_reparacion <= 0 || asignacion.id_taller <= 0 || asignacion.cantidad <= 0) {
            return "redirect:/reparacion-taller/nueva"
        }
        reparacionTallerServicio.guardar(asignacion)
        return "redirect:/reparacion-talleres"
    }

    @GetMapping("/reparacion-taller/borrar/{idReparacion}/{idTaller}")
    fun borrarAsignacion(
        @PathVariable idReparacion: Int,
        @PathVariable idTaller: Int
    ): String {
        reparacionTallerServicio.borrar(idReparacion, idTaller)
        return "redirect:/reparacion-talleres"
    }
}