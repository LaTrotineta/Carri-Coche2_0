package com.github.La_Trotineta.Carri_Coche_2.controller

import com.github.La_Trotineta.Carri_Coche_2.model.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.service.ReparacionServicio
import org.springframework.core.io.ResourceLoader
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion
 */
@Controller
class ReparacionesController(
    private val reparacionServicio: ReparacionServicio,
    private val resourceLoader: ResourceLoader
) {
    // 1. LISTAR
    @GetMapping("/reparaciones")
    fun listarReparaciones(
        @RequestParam(name = "matricula", required = false) matricula: String?,
        model: Model
    ): String {
        val listaReparaciones = reparacionServicio.listar()
        val valores = when {
            !matricula.isNullOrBlank() -> listaReparaciones.filter { it.matricula == matricula }
            else -> listaReparaciones
        }
        model.addAttribute("listaReparaciones", listaReparaciones)
        model.addAttribute("reparaciones", valores)
        model.addAttribute("matricula", matricula)
        return "reparaciones/reparaciones"
    }

    // 2. DETALLE
    @GetMapping("/reparacion/{id_reparacion}")
    fun verReparacion(@PathVariable id_reparacion: Int, model: Model): String {
        val reparacion = reparacionServicio.buscar(id_reparacion) ?: return "error"
        model.addAttribute("reparacion", reparacion)
        return "reparaciones/detalleReparacion"
    }

    // ENDPOINT PARA SERVIR LA IMAGEN DESDE BD
    @GetMapping("/reparacion/imagen/{id_reparacion}")
    @ResponseBody
    fun verImagenReparacion(@PathVariable id_reparacion: Int): ResponseEntity<ByteArray> {
        val imagen = reparacionServicio.buscar(id_reparacion)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    // 3. FORMULARIO NUEVA REPARACIÓN
    @GetMapping("/reparacion/nueva")
    fun nuevaReparacion(model: Model): String {
        val siguienteId = (reparacionServicio.listar().maxOfOrNull { it.id_reparacion } ?: 0) + 1
        val reparacionVacia = Reparacion(
            id_reparacion = siguienteId,
            matricula = "",
            descripcion = "",
            fecha_entrada = "",
            estado = "PENDIENTE",
            coste_total = 0.0
        )
        model.addAttribute("reparacion", reparacionVacia)
        model.addAttribute("titulo", "Nueva Reparación")
        return "reparaciones/formReparacion"
    }

    // 4. FORMULARIO EDITAR REPARACIÓN
    @GetMapping("/reparacion/editar/{id_reparacion}")
    fun editarReparacion(@PathVariable id_reparacion: Int, model: Model): String {
        val reparacion = reparacionServicio.buscar(id_reparacion) ?: return "redirect:/reparaciones"
        model.addAttribute("reparacion", reparacion)
        model.addAttribute("titulo", "Editar Reparación")
        return "reparaciones/formReparacion"
    }

    // 5. PROCESAR GUARDADO (Crear y editar)
    @PostMapping("/reparacion/guardar")
    fun guardarReparacion(
        @ModelAttribute reparacion: Reparacion,
        @RequestParam("archivoAdjunto", required = false) file: MultipartFile?
    ): String {
        if (file != null && !file.isEmpty) {
            reparacion.rutaImagen = file.bytes
        } else {
            reparacion.rutaImagen = reparacionServicio.buscar(reparacion.id_reparacion)?.rutaImagen
        }
        reparacionServicio.guardar(reparacion)
        return "redirect:/reparaciones"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/reparacion/borrar/{id_reparacion}")
    fun borrarReparacion(@PathVariable id_reparacion: Int): String {
        reparacionServicio.borrar(id_reparacion)
        return "redirect:/reparaciones"
    }
}