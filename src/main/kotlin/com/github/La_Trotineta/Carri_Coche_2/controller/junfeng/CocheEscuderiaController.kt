package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheEscuderiaService
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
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
    // 1. LISTAR (Filtrado por coche y/o escudería)
    @GetMapping("/coches-escuderias")
    fun listarCochesEscuderias(
        @RequestParam(name = "matricula", required = false) matricula: String?,
        @RequestParam(name = "idEscuderia", required = false) idEscuderia: Int?,
        model: Model
    ): String {
        var valores = cocheEscuderiaService.listar()
        if (!matricula.isNullOrBlank()) {
            valores = valores.filter { it.matricula == matricula }
        }
        if (idEscuderia != null) {
            valores = valores.filter { it.idEscuderia == idEscuderia }
        }

        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("listaEscuderias", escuderiaService.listar())
        model.addAttribute("cochesEscuderias", valores)
        model.addAttribute("matricula", matricula)
        model.addAttribute("idEscuderia", idEscuderia)
        return "coches-escuderias/coches-escuderias"
    }

    // 2. DETALLE
    @GetMapping("/coche-escuderia/{matricula}/{idEscuderia}")
    fun verCocheEscuderia(
        @PathVariable matricula: String,
        @PathVariable idEscuderia: Int,
        model: Model
    ): String {
        val cocheEscuderia = cocheEscuderiaService.buscar(matricula, idEscuderia) ?: return "error"
        model.addAttribute("cocheEscuderia", cocheEscuderia)
        return "coches-escuderias/detalleCocheEscuderia"
    }

    // 3. FORMULARIO NUEVA RELACIÓN
    @GetMapping("/coche-escuderia/nuevo")
    fun nuevoCocheEscuderia(model: Model): String {
        model.addAttribute("cocheEscuderia", CocheEscuderia())
        model.addAttribute("listaCoches", cocheService.listar())
        model.addAttribute("listaEscuderias", escuderiaService.listar())
        model.addAttribute("titulo", "Nueva Relación Coche - Escudería")
        return "coches-escuderias/formCocheEscuderia"
    }

    // 4. PROCESAR GUARDADO
    @PostMapping("/coche-escuderia/guardar")
    fun guardarCocheEscuderia(@ModelAttribute cocheEscuderia: CocheEscuderia): String {
        cocheEscuderiaService.guardar(cocheEscuderia)
        return "redirect:/coches-escuderias"
    }

    // 5. PROCESAR BORRADO
    @GetMapping("/coche-escuderia/borrar/{matricula}/{idEscuderia}")
    fun borrarCocheEscuderia(
        @PathVariable matricula: String,
        @PathVariable idEscuderia: Int
    ): String {
        cocheEscuderiaService.borrar(matricula, idEscuderia)
        return "redirect:/coches-escuderias"
    }
}
