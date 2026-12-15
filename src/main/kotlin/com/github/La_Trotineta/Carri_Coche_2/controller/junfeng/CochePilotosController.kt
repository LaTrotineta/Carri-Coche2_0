package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CochePiloto
import com.github.La_Trotineta.Carri_Coche_2.service.alex.PilotoService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CochesPilotosService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Junfeng
 * Entidad: CochePiloto
 */
@Controller
class CochePilotosController(
    private val cochesPilotosService: CochesPilotosService,
    private val cocheService: CocheService,
    private val pilotoService: PilotoService
) {
    // 1. LISTAR (Filtrado por coche y/o piloto)
    @GetMapping("/coches-pilotos")
    fun listarCochesPilotos(
        @RequestParam(name = "matricula", required = false) matricula: String?,
        @RequestParam(name = "idPiloto", required = false) idPiloto: Int?,
        model: Model
    ): String {
        var valores = cochesPilotosService.listar()
        if (!matricula.isNullOrBlank()) {
            valores = valores.filter { it.matricula == matricula }
        }
        if (idPiloto != null) {
            valores = valores.filter { it.idPiloto == idPiloto }
        }

        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("listaPilotos", pilotoService.listar())
        model.addAttribute("cochesPilotos", valores)
        model.addAttribute("matricula", matricula)
        model.addAttribute("idPiloto", idPiloto)
        return "coches-pilotos/coches-pilotos"
    }

    // 2. DETALLE
    @GetMapping("/coche-piloto/{matricula}/{idPiloto}")
    fun verCochePiloto(
        @PathVariable matricula: String,
        @PathVariable idPiloto: Int,
        model: Model
    ): String {
        val cochePiloto = cochesPilotosService.buscar(matricula, idPiloto) ?: return "error"
        model.addAttribute("cochePiloto", cochePiloto)
        return "coches-pilotos/detalleCochePiloto"
    }

    // 3. FORMULARIO NUEVA RELACIÓN
    @GetMapping("/coche-piloto/nuevo")
    fun nuevoCochePiloto(model: Model): String {
        model.addAttribute("cochePiloto", CochePiloto())
        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("listaPilotos", pilotoService.listar())
        model.addAttribute("titulo", "Nueva Relación Coche - Piloto")
        return "coches-pilotos/formCochePiloto"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/coche-piloto/guardar")
    fun guardarCochePiloto(@ModelAttribute cochePiloto: CochePiloto): String {
        cochesPilotosService.guardar(cochePiloto)
        return "redirect:/coches-pilotos"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/coche-piloto/borrar/{matricula}/{idPiloto}")
    fun borrarCochePiloto(
        @PathVariable matricula: String,
        @PathVariable idPiloto: Int
    ): String {
        cochesPilotosService.borrar(matricula, idPiloto)
        return "redirect:/coches-pilotos"
    }
}
