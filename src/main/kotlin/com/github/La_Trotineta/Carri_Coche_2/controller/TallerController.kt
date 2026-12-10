package com.github.La_Trotineta.Carri_Coche_2.controller

import com.github.La_Trotineta.Carri_Coche_2.model.Taller
import com.github.La_Trotineta.Carri_Coche_2.service.TallerService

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

@Controller
class TallerController  (
    private val tallerService : TallerService,
    private val resourceLoader: ResourceLoader
)
     {

        private val rutaStatic = "img/circuito.jpg"

        @GetMapping("/talleres")
        fun listarTalleres(@RequestParam(name = "ciudad", required = false) ciudad: String?, model: Model): String {
            val listaTalleres = tallerService.listar();

            val valores = when {
                ciudad != null && ciudad != "" -> listaTalleres.filter { it.ciudad == ciudad }
                else -> listaTalleres
            }
            model.addAttribute("listaTalleres", listaTalleres)
            model.addAttribute("talleres", valores)
            model.addAttribute("ciudad", ciudad)
            return "talleres/talleres"
        }

        @GetMapping("/taller/{id_taller}")
        fun verTaller(@PathVariable id_taller: Int, model: Model): String {
            val taller = tallerService.buscar(id_taller) ?: return "error"
            model.addAttribute("taller", taller)
            return "talleres/detalleTaller"
        }

        @GetMapping("/taller/nuevo")
        fun nuevaTaller(model: Model): String {
            val tallerVacia = Taller(tallerService.listar().last().id_taller + 1, "", "", "", 0.0, rutaStatic)
            model.addAttribute("taller", tallerVacia)
            model.addAttribute("titulo", "Nueva Taller")
            return "talleres/formTaller"
        }

        @GetMapping("/taller/editar/{id_taller}")
        fun editarTaller(@PathVariable id_taller: Int, model: Model): String {
            val taller = tallerService.buscar(id_taller) ?: return "redirect:/talleres"
            model.addAttribute("taller", taller)
            model.addAttribute("titulo", "Editar Taller")
            return "talleres/formTaller"
        }

        @PostMapping("/taller/guardar")
        fun guardarTaller(@ModelAttribute taller: Taller, @RequestParam("archivoAdjunto") file: MultipartFile?): String {
            if (file != null) {
                try {
                    val uploadDir = resourceLoader.getResource("classpath:static/uploads/talleres/").file.absolutePath

                    val directory = File(uploadDir)
                    if (!directory.exists()) {
                        directory.mkdirs()
                    }

                    val fileName = file.originalFilename

                    val destinationPath = Paths.get(uploadDir, fileName)
                    Files.copy(file.inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING)

                    taller.rutaImagen = "/uploads/$fileName"
                }catch (e: IOException) {
                    taller.rutaImagen = ""
                }
            } else {
                taller.rutaImagen = ""
            }
            tallerService.guardar(taller)
            return "redirect:/talleres"
        }

        @GetMapping("/taller/borrar/{id_taller}")
        fun borrarTaller(@PathVariable id_taller: Int): String {
            tallerService.borrar(id_taller)
            return "redirect:/talleres"
        }

}