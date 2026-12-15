package com.github.La_Trotineta.Carri_Coche_2.controller.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
import com.github.La_Trotineta.Carri_Coche_2.service.junfeng.EscuderiaService
import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

/**
 * @author Junfeng
 * Entidad: Escuderia
 */
@Controller
class EscuderiaController(
    private val escuderiaService: EscuderiaService,
    private val resourceLoader: ResourceLoader
) {

    @GetMapping("/escurerias")
    fun listarEscuderias(@RequestParam(name = "pais", required = false) pais: String?, model: Model): String {
        val listaEscuderia = escuderiaService.listar()
        val valores = when {
            pais != null && pais != "" -> listaEscuderia.filter { it.pais == pais }
            else -> listaEscuderia
        }
        model.addAttribute("listaEscuderia", listaEscuderia)
        model.addAttribute("escuderias", valores)
        model.addAttribute("pais", pais)
        return "escurerias/escurerias"
    }

    @GetMapping("/escuderia/{id}")
    fun verCoche(@PathVariable id: Int, model: Model): String {
        val escuderia: Escuderia = escuderiaService.buscar(id) ?: return "error"
        model.addAttribute("escuderia", escuderia)
        return "coches/detalleCoche"
    }

    @GetMapping("/escuderia/nuevo")
    fun nueva(model: Model): String {
        val escuderiaVacio = Escuderia(null, "", "", 0, 0.0)
        model.addAttribute("escuderia", escuderiaVacio)
        model.addAttribute("titulo", "Nueva Coche")

        return "coches/formCoche"
    }

    @GetMapping("/escuderia/editar/{id}")
    fun editarCoche(@PathVariable id: Int, model: Model): String {
        val coche = escuderiaService.buscar(id) ?: return "redirect:/coches"
        model.addAttribute("escuderia", coche)
        model.addAttribute("titulo", "Editar Coche")
        return "coches/formCoche"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/escuderia/guardar")
    fun guardarCoche(
        @ModelAttribute escuderia: Escuderia,
        @RequestParam("archivoAdjunto") file: MultipartFile?
    ): String {
        if (file != null) {
            try {
                val uploadDir = resourceLoader.getResource("classpath:static/uploads/coches/").file.absolutePath

                val directory = File(uploadDir)
                if (!directory.exists()) {
                    directory.mkdirs()
                }

                val fileName = file.originalFilename

                val destinationPath = Paths.get(uploadDir, fileName)
                Files.copy(file.inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING)

//                escuderia.rutaImagen = "/uploads/$fileName"
            } catch (e: IOException) {
//                escuderia.rutaImagen = ""
            }
        } else {
//            escuderia.rutaImagen = ""
        }
        escuderiaService.guardar(escuderia)
        return "redirect:/escuderias"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/escuderia/borrar/{id}")
    fun borrarCoche(@PathVariable id: Int): String {
        escuderiaService.borrar(id)
        return "redirect:/escuderias"
    }
}