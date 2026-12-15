package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.EscuderiaService
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.ResourceLoader
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseBody
import org.springframework.web.multipart.MultipartFile
import kotlin.collections.isNotEmpty

/**
 * @author Junfeng
 * Entidad: Escuderia
 */
@Controller
class EscuderiaController(
    private val escuderiaService: EscuderiaService,
) {
    @GetMapping("/escuderias")
    fun listarEscuderias(@RequestParam(name = "pais", required = false) pais: String?, model: Model): String {
        val listaEscuderia = escuderiaService.listar()
        val valores = when {
            pais != null && pais != "" -> listaEscuderia.filter { it.pais == pais }
            else -> listaEscuderia
        }
        model.addAttribute("listaEscuderia", listaEscuderia)
        model.addAttribute("escuderias", valores)
        model.addAttribute("pais", pais)
        return "escuderias/escuderias"
    }

    @GetMapping("/escuderia/{id}")
    fun verCoche(@PathVariable id: Int, model: Model): String {
        val escuderia: Escuderia = escuderiaService.buscar(id) ?: return "error"
        model.addAttribute("escuderia", escuderia)
        return "escuderias/detalleEscuderia"
    }

    @GetMapping("/escuderia/nuevo")
    fun nuevaEscuderia(model: Model): String {
        val escuderiaVacio = Escuderia((escuderiaService.listar().maxOfOrNull { it.idEscuderia }?:0 ) + 1, "", "", 0, 0.0)
        model.addAttribute("escuderia", escuderiaVacio)
        model.addAttribute("titulo", "Nueva Escuderia")

        return "escuderias/formEscuderia"
    }

    @GetMapping("/escuderia/editar/{id}")
    fun editarEscuderia(@PathVariable id: Int, model: Model): String {
        val coche = escuderiaService.buscar(id) ?: return "redirect:/escuderias"
        model.addAttribute("escuderia", coche)
        model.addAttribute("titulo", "Editar Coche")
        return "escuderias/formEscuderia"
    }

    @GetMapping("/escuderia/imagen/{id}")
    @ResponseBody
    fun verImagenCoche(@PathVariable id: Int): ResponseEntity<ByteArray> {
        val imagen = escuderiaService.buscar(id)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping("/escuderia/guardar")
    fun guardarEscuderia(
        @ModelAttribute escuderia: Escuderia,
        @RequestParam("archivoAdjunto") file: MultipartFile?
    ): String {
        escuderia.rutaImagen = file?.bytes
        escuderiaService.guardar(escuderia)
        return "redirect:/escuderias"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/escuderia/borrar/{id}")
    fun borrarEscuderia(@PathVariable id: Int): String {
        escuderiaService.borrar(escuderiaService.buscar(id) as Escuderia)
        return "redirect:/escuderias"
    }

    @GetMapping("/escuderia/importar")
    fun importarEscuderia(@Value("classpath:data/escuderias.csv") archivo: Resource): String {
        for (escuderia in GestorCSV(archivo.filePath).leerCSV<Escuderia>()) {
            escuderiaService.guardar(escuderia)
        }
        return "redirect:/escuderias"
    }
}