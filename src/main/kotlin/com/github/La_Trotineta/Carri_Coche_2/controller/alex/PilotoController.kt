package com.github.La_Trotineta.Carri_Coche_2.controller.alex

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto
import com.github.La_Trotineta.Carri_Coche_2.service.alex.PilotoService
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.ResourceLoader
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

/**
 * @author Alexander Juan Drago
 * Entidad: Circuitos, Piloto
 */
@Controller
class PilotoController(
    private val pilotoService: PilotoService,
    private val resourceLoader: ResourceLoader
) {
    // 1. LISTAR (Filtrado por nacionalidad y/o escudería)
    @GetMapping("/pilotos")
    fun listarPilotos(
        @RequestParam(name = "nacionalidad", required = false) nacionalidad: String?,
        @RequestParam(name = "escuderia", required = false) escuderia: String?,
        model: Model
    ): String {
        val listaPilotos = pilotoService.listar()
        var valores = listaPilotos
        if (!nacionalidad.isNullOrBlank()) {
            valores = valores.filter { it.nacionalidad == nacionalidad }
        }
        if (!escuderia.isNullOrBlank()) {
            valores = valores.filter { it.escuderia == escuderia }
        }
        model.addAttribute("listaPilotos", listaPilotos)
        model.addAttribute("pilotos", valores)
        model.addAttribute("nacionalidad", nacionalidad)
        model.addAttribute("escuderia", escuderia)
        return "pilotos/pilotos"
    }

    // 2. DETALLE
    @GetMapping("/piloto/{id_piloto}")
    fun verPiloto(@PathVariable id_piloto: Int, model: Model): String {
        val piloto = pilotoService.buscar(id_piloto) ?: return "error"
        model.addAttribute("piloto", piloto)
        return "pilotos/detallePiloto"
    }

    // ENDPOINT PARA SERVIR LA IMAGEN DESDE BD
    @GetMapping("/piloto/imagen/{id_piloto}")
    @ResponseBody
    fun verImagenPiloto(@PathVariable id_piloto: Int): ResponseEntity<ByteArray> {
        val imagen = pilotoService.buscar(id_piloto)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    // 3. FORMULARIO NUEVO PILOTO
    @GetMapping("/piloto/nuevo")
    fun nuevoPiloto(model: Model): String {
        val siguienteId = (pilotoService.listar().maxOfOrNull { it.id_piloto } ?: 0) + 1
        val pilotoVacio = Piloto(
            id_piloto = siguienteId,
            nombre = "",
            escuderia = "",
            nacionalidad = "",
            puntos = 0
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
        @RequestParam("archivoAdjunto", required = false) file: MultipartFile?
    ): String {
        if (file != null && !file.isEmpty) {
            piloto.rutaImagen = file.bytes
        } else {
            // Si está editando y no sube foto nueva, mantiene la que ya tenía en BD
            piloto.rutaImagen = pilotoService.buscar(piloto.id_piloto)?.rutaImagen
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

    // 7. IMPORTAR CSV
    @GetMapping("/piloto/importar")
    fun importarPilotos(@Value("classpath:data/pilotos.csv") archivo: Resource): String {
        for (piloto in GestorCSV(archivo.filePath).leerCSV<Piloto>()) {
            pilotoService.guardar(piloto)
        }
        return "redirect:/pilotos"
    }
}