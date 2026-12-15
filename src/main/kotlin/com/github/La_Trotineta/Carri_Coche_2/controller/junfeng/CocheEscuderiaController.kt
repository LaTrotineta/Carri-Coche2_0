package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Participacion
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheEscuderiaService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.EscuderiaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*

/**
 * @author Junfeng
 * Entidad: CocheEscuderia
 */
@Controller
class CocheEscuderiaController(
    private val cocheEscuderiaService: CocheEscuderiaService,
    private val cocheService: CocheService,
    private val escuderiaService: EscuderiaService
) {
    @GetMapping("/coches-escuderias")
    fun listarParticipaciones(
        @RequestParam(name = "matricula", required = false) matricula: String?,
        @RequestParam(name = "idEscuderia", required = false) idEscuderia: Int?,
        model: Model
    ): String {
        var valores = cocheEscuderiaService.listar()
        if (matricula != null) {
            valores = valores.filter { it.matricula == matricula }
        }
        if (idEscuderia != null) {
            valores = valores.filter { it.idEscuderia == idEscuderia }
        }

        model.addAttribute("listaCircuitos", cocheService.listar())
        model.addAttribute("listaPilotos", escuderiaService.listar())
        model.addAttribute("participaciones", valores)
        model.addAttribute("idCircuito", matricula)
        model.addAttribute("idPiloto", idEscuderia)
        return "coches-escuderias/coches-escuderias"
    }

    // 2. DETALLE
    @GetMapping("/coche-escuderia/{matricula}/{idEscuderia}")
    fun verParticipacion(
        @PathVariable matricula: String,
        @PathVariable idEscuderia: Int,
        model: Model
    ): String {
        val participacion = cocheEscuderiaService.buscar(matricula, idEscuderia) ?: return "error"
        model.addAttribute("participacion", participacion)
        return "participaciones/detalleParticipacion"
    }

    // 3. FORMULARIO NUEVA PARTICIPACIÓN
    @GetMapping("/coche-escuderia/nueva")
    fun nuevaParticipacion(model: Model): String {
        model.addAttribute("participacion", Participacion())
        model.addAttribute("listaCircuitos", cocheService.listar())
        model.addAttribute("listaPilotos", escuderiaService.listar())
        model.addAttribute("titulo", "Nueva Participación")
        return "coche-escuderia/formParticipacion"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/coche-escuderia/guardar")
    fun guardarParticipacion(@ModelAttribute cocheEscuderia: CocheEscuderia): String {
        cocheEscuderiaService.guardar(cocheEscuderia)
        return "redirect:/coches-escuderias"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/coche-escuderia/borrar/{matricula}/{idEscuderia}")
    fun borrarParticipacion(
        @PathVariable matricula: String,
        @PathVariable idEscuderia: Int
    ): String {
        cocheEscuderiaService.borrar(matricula, idEscuderia)
        return "redirect:/participaciones"
    }
}