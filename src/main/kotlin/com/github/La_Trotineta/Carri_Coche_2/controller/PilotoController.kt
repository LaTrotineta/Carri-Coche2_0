package com.github.La_Trotineta.Carri_Coche_2.controller

import com.github.La_Trotineta.Carri_Coche_2.model.Piloto
import com.github.La_Trotineta.Carri_Coche_2.service.PilotoService
import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption

/**
 * @author Alexander Juan Drago
 * Entidad: Circuitos, Piloto
 */
@Controller
class PilotoController(
    private val pilotoService: PilotoService,
    private val resourceLoader: ResourceLoader
) {
    private val rutaStatic = "img/piloto.jpeg"

    // 1. LISTAR (Filtrado por nacionalidad)
    @GetMapping("/pilotos")
    fun listarPilotos(@RequestParam(name = "nacionalidad") nacionalidad: String?, model: Model): String {
        val listaPilotos = pilotoService.listar()
        val valores = when {
            !nacionalidad.isNullOrBlank() -> listaPilotos.filter { it.nacionalidad == nacionalidad }
            else -> listaPilotos
        }
        model.addAttribute("listaPilotos", listaPilotos)
        model.addAttribute("pilotos", valores)
        model.addAttribute("nacionalidad", nacionalidad)
        return "pilotos/pilotos"
    }

    // 2. DETALLE
    @GetMapping("/piloto/{id_piloto}")
    fun verPiloto(@PathVariable id_piloto: Int, model: Model): String {
        val piloto = pilotoService.buscar(id_piloto) ?: return "error"
        model.addAttribute("piloto", piloto)
        return "pilotos/detallePiloto"
    }

    // 3. FORMULARIO NUEVO PILOTO
    @GetMapping("/piloto/nuevo")
    fun nuevoPiloto(model: Model): String {
        val siguienteId = (pilotoService.listar().maxOfOrNull { it.id_piloto ?: 0 } ?: 0) + 1
        val pilotoVacio = Piloto(
            id_piloto = siguienteId,
            nombre = "",
            escuderia = "",
            nacionalidad = "",
            puntos = 0,
            rutaImagen = rutaStatic
        )
        model.addAttribute("piloto", pilotoVacio)
        model.addAttribute("titulo", "Nuevo Piloto")
        return "pilotos/formPiloto"
    }

    // 4. FORMULARIO EDITAR PILOTO
    @GetMapping("/piloto/editar/{id_piloto}")
    fun editarPiloto(@PathVariable id_piloto: Int, model: Model): String {
        val piloto = pilotoService.buscar(id_piloto) ?: return "redirect:/pilotos"
        model.addAttribute("piloto", piloto)
        model.addAttribute("titulo", "Editar Piloto")
        return "pilotos/formPiloto"
    }

    // 5. PROCESAR GUARDADO (Crear y editar)
    @PostMapping("/piloto/guardar")
    fun guardarPiloto(
        @ModelAttribute piloto: Piloto,
        @RequestParam("archivoAdjunto") file: MultipartFile?
    ): String {
        if (file != null && !file.isEmpty) {
            try {
                val uploadDir = resourceLoader.getResource("classpath:static/uploads/pilotos/").file.absolutePath

                val directory = File(uploadDir)
                if (!directory.exists()) {
                    directory.mkdirs()
                }

                val fileName = file.originalFilename ?: "piloto_${System.currentTimeMillis()}.jpg"
                val destinationPath = Paths.get(uploadDir, fileName)
                Files.copy(file.inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING)

                piloto.rutaImagen = "/uploads/pilotos/$fileName"
            } catch (e: IOException) {
                if (piloto.rutaImagen.isBlank()) piloto.rutaImagen = rutaStatic
            }
        } else if (piloto.rutaImagen.isBlank()) {
            // Si no se sube archivo nuevo y no tenía imagen previa, asigna la imagen por defecto
            piloto.rutaImagen = rutaStatic
        }

        pilotoService.guardar(piloto)
        return "redirect:/pilotos"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/piloto/borrar/{id_piloto}")
    fun borrarPiloto(@PathVariable id_piloto: Int): String {
        pilotoService.borrar(id_piloto)
        return "redirect:/pilotos"
    }
}