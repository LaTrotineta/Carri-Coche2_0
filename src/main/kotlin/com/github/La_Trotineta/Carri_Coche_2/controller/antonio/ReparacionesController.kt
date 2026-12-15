package com.github.La_Trotineta.Carri_Coche_2.controller.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.ReparacionServicio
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
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacions
 * */


@Controller
class ReparacionesController(
    private val reparacionesServicio: ReparacionServicio,
    private val resourceLoader: ResourceLoader
) {

    private val rutaStatic = "img/circuito.jpg"


    @GetMapping("/reparaciones")
    fun listarReparacions(
        @RequestParam(name = "descripcion", required = false) descripcion: String?,
        model: Model
    ): String {
        val listaReparacions = reparacionesServicio.listar()
        val valores = when {
            descripcion != null && descripcion != "" -> listaReparacions.filter { it.descripcion == descripcion }
            else -> listaReparacions
        }
        model.addAttribute("listareparaciones", listaReparacions)
        model.addAttribute("reparaciones", valores)
        model.addAttribute("descripcion", descripcion)
        return "reparaciones/reparaciones"
    }

    // 2. DETALLE
    @GetMapping("/reparaciones/{id_reparaciones}")
    fun verReparacion(@PathVariable id_reparaciones: Int, model: Model): String {
        val reparaciones = reparacionesServicio.buscar(id_reparaciones) ?: return "error"
        model.addAttribute("reparaciones", reparaciones)
        return "reparaciones/detalleReparacion"
    }

    @GetMapping("/reparaciones/nuevo")
    fun nuevaReparacion(model: Model): String {
        val reparacionesVacio =
            Reparacion(reparacionesServicio.listar().last().id_reparacion + 1, "", "", "", "", 0.0, rutaStatic)
        model.addAttribute("reparaciones", reparacionesVacio)
        model.addAttribute("titulo", "Nueva Reparacion")
        return "reparaciones/formReparacion"
    }

    @GetMapping("/reparaciones/editar/{id_reparaciones}")
    fun editarReparacion(@PathVariable id_reparaciones: Int, model: Model): String {
        val reparaciones = reparacionesServicio.buscar(id_reparaciones) ?: return "redirect:/reparaciones"
        model.addAttribute("reparaciones", reparaciones)
        model.addAttribute("titulo", "Editar Reparacion")
        return "reparaciones/formReparacion"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/reparaciones/guardar")
    fun guardarReparacion(
        @ModelAttribute reparaciones: Reparacion,
        @RequestParam("archivoAdjunto") file: MultipartFile?
    ): String {
        if (file != null) {
            try {
                val uploadDir = resourceLoader.getResource("classpath:static/uploads/reparaciones/").file.absolutePath

                val directory = File(uploadDir)
                if (!directory.exists()) {
                    directory.mkdirs()
                }

                val fileName = file.originalFilename

                val destinationPath = Paths.get(uploadDir, fileName)
                Files.copy(file.inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING)

                reparaciones.rutaImagen = "/uploads/$fileName"
            } catch (e: IOException) {
                reparaciones.rutaImagen = ""
            }
        } else {
            reparaciones.rutaImagen = ""
        }
        reparacionesServicio.guardar(reparaciones)
        return "redirect:/reparaciones"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/reparaciones/borrar/{id_reparaciones}")
    fun borrarReparacion(@PathVariable id_reparaciones: Int): String {
        reparacionesServicio.borrar(id_reparaciones)
        return "redirect:/reparaciones"
    }
}