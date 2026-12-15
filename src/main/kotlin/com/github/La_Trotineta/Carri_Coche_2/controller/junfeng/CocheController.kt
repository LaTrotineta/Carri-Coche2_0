package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.CocheService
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

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Controller
class CocheController(
    private val cocheService: CocheService,
) {
    @GetMapping("/coches")
    fun listarCoches(@RequestParam(name = "marca", required = false) marca: String?, model: Model): String {
        val listaCoche = cocheService.listar()
        val valores = when {
            marca != null && marca != "" -> listaCoche.filter { it.marca == marca }
            else -> listaCoche
        }
        model.addAttribute("listaCoches", listaCoche)
        model.addAttribute("coches", valores)
        model.addAttribute("marca", marca)
        return "coches/coches"
    }

    @GetMapping("/coche/{matricula}")
    fun verCoche(@PathVariable matricula: String, model: Model): String {
        val coche: Coche = cocheService.buscar(matricula) ?: return "error"
        model.addAttribute("coche", coche)
        return "coches/detalleCoche"
    }

    @GetMapping("/coche/imagen/{matricula}")
    @ResponseBody
    fun verImagenCoche(@PathVariable matricula: String): ResponseEntity<ByteArray> {
        val imagen = cocheService.buscar(matricula)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/coche/nuevo")
    fun nueva(model: Model): String {
        val cocheVacio = Coche("", "", "", 0, 0.0)
        model.addAttribute("coche", cocheVacio)
        model.addAttribute("titulo", "Nueva Coche")

        return "coches/formCoche"
    }

    @GetMapping("/coche/editar/{matricula}")
    fun editarCoche(@PathVariable matricula: String, model: Model): String {
        val coche = cocheService.buscar(matricula) ?: return "redirect:/coches"
        model.addAttribute("coche", coche)
        model.addAttribute("titulo", "Editar Coche")
        return "coches/formCoche"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/coche/guardar")
    fun guardarCoche(@ModelAttribute coche: Coche, @RequestParam("archivoAdjunto") file: MultipartFile?): String {
        coche.rutaImagen = file?.bytes
        cocheService.guardar(coche)
        return "redirect:/coches"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/coche/borrar/{matricula}")
    fun borrarCoche(@PathVariable matricula: String): String {
        if (cocheService.buscar(matricula) != null) {
            cocheService.borrar(cocheService.buscar(matricula) as Coche)
        }
        return "redirect:/coches"
    }

    @GetMapping("/coche/importar")
    fun importarEscuderia(@Value("classpath:data/coches.csv") archivo: Resource): String {
        for (coche in GestorCSV(archivo.filePath).leerCSV<Coche>()) {
            cocheService.guardar(coche)
        }
        return "redirect:/coches"
    }
}