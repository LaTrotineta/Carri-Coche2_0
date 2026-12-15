package com.github.La_Trotineta.Carri_Coche_2.controller.alex

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Circuito
import com.github.La_Trotineta.Carri_Coche_2.service.alex.CircuitoService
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
class CircuitoController(
    private val circuitoService: CircuitoService,
    private val resourceLoader: ResourceLoader
) {
    // 1. LISTAR
    @GetMapping("/circuitos")
    fun listarCircuitos(@RequestParam(name = "pais", required = false) pais: String?, model: Model): String {
        val listaCircuitos = circuitoService.listar()
        val valores = when {
            !pais.isNullOrBlank() -> listaCircuitos.filter { it.pais == pais }
            else -> listaCircuitos
        }
        model.addAttribute("listaCircuitos", listaCircuitos)
        model.addAttribute("circuitos", valores)
        model.addAttribute("pais", pais)
        return "circuitos/circuitos"
    }

    // 2. DETALLE
    @GetMapping("/circuito/{id_circuito}")
    fun verCircuito(@PathVariable id_circuito: Int, model: Model): String {
        val circuito = circuitoService.buscar(id_circuito) ?: return "error"
        model.addAttribute("circuito", circuito)
        return "circuitos/detalleCircuito"
    }

    // ENDPOINT PARA SERVIR LA IMAGEN DESDE BD
    @GetMapping("/circuito/imagen/{id_circuito}")
    @ResponseBody
    fun verImagenCircuito(@PathVariable id_circuito: Int): ResponseEntity<ByteArray> {
        val imagen = circuitoService.buscar(id_circuito)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    // 3. FORMULARIO NUEVO CIRCUITO
    @GetMapping("/circuito/nuevo")
    fun nuevoCircuito(model: Model): String {
        val siguienteId = (circuitoService.listar().maxOfOrNull { it.id_circuito } ?: 0) + 1
        val circuitoVacio = Circuito(
            id_circuito = siguienteId,
            nombre = "",
            pais = "",
            curvas = 0,
            longitud = 0.0
        )
        model.addAttribute("circuito", circuitoVacio)
        model.addAttribute("titulo", "Nuevo Circuito")
        return "circuitos/formCircuito"
    }

    // 4. FORMULARIO EDITAR CIRCUITO
    @GetMapping("/circuito/editar/{id_circuito}")
    fun editarCircuito(@PathVariable id_circuito: Int, model: Model): String {
        val circuito = circuitoService.buscar(id_circuito) ?: return "redirect:/circuitos"
        model.addAttribute("circuito", circuito)
        model.addAttribute("titulo", "Editar Circuito")
        return "circuitos/formCircuito"
    }

    // 5. PROCESAR GUARDADO (Crear y editar)
    @PostMapping("/circuito/guardar")
    fun guardarCircuito(
        @ModelAttribute circuito: Circuito,
        @RequestParam("archivoAdjunto", required = false) file: MultipartFile?
    ): String {
        if (file != null && !file.isEmpty) {
            circuito.rutaImagen = file.bytes
        } else {
            // Si está editando y no sube foto nueva, mantiene la que ya tenía en BD
            circuito.rutaImagen = circuitoService.buscar(circuito.id_circuito)?.rutaImagen
        }
        circuitoService.guardar(circuito)
        return "redirect:/circuitos"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/circuito/borrar/{id_circuito}")
    fun borrarCircuito(@PathVariable id_circuito: Int): String {
        circuitoService.borrar(id_circuito)
        return "redirect:/circuitos"
    }

    // 7. IMPORTAR CSV
    @GetMapping("/circuito/importar")
    fun importarCircuitos(@Value("classpath:data/circuitos.csv") archivo: Resource): String {
        for (circuito in GestorCSV(archivo.filePath).leerCSV<Circuito>()) {
            circuitoService.guardar(circuito)
        }
        return "redirect:/circuitos"
    }
}