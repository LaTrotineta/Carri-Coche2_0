package com.github.La_Trotineta.Carri_Coche_2.controller.antonio

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import com.github.La_Trotineta.Carri_Coche_2.service.antonio.MecanicoServicio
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
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import kotlin.collections.isNotEmpty

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 * */


@Controller
class MecanicoController(
    private val mecanicoServicio: MecanicoServicio,
) {
    @GetMapping("/mecanicos")
    fun listarMecanicos(
        @RequestParam(name = "especialidad", required = false) especialidad: String?,
        model: Model
    ): String {
        val listaMecanicos = mecanicoServicio.listar()
        val valores = when {
            especialidad != null && especialidad != "" -> listaMecanicos.filter { it.especialidad == especialidad }
            else -> listaMecanicos
        }
        model.addAttribute("listamecanicos", listaMecanicos)
        model.addAttribute("mecanicos", valores)
        model.addAttribute("especialidad", especialidad)
        return "mecanicos/mecanicos"
    }

    // 2. DETALLE
    @GetMapping("/mecanico/{id_mecanico}")
    fun verMecanico(@PathVariable id_mecanico: Int, model: Model): String {
        val mecanico = mecanicoServicio.buscar(id_mecanico) ?: return "error"
        model.addAttribute("mecanico", mecanico)
        return "mecanicos/detalleMecanico"
    }

    @GetMapping("/mecanico/nuevo")
    fun nuevoMecanico(model: Model): String {
        val mecanicoVacio = Mecanico((mecanicoServicio.listar().last().id_mecanico ?: 0) + 1, "", "", 0, 0.0)
        model.addAttribute("mecanico", mecanicoVacio)
        model.addAttribute("titulo", "Nuevo Mecanico")
        return "mecanicos/formMecanico"
    }

    @GetMapping("/mecanico/editar/{id_mecanico}")
    fun editarMecanico(@PathVariable id_mecanico: Int, model: Model): String {
        val mecanico = mecanicoServicio.buscar(id_mecanico) ?: return "redirect:/mecanicos"
        model.addAttribute("mecanico", mecanico)
        model.addAttribute("titulo", "Editar Mecanico")
        return "mecanicos/formMecanico"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/mecanico/guardar")
    fun guardarMecanico(
        @ModelAttribute mecanico: Mecanico,
        @RequestParam("archivoAdjunto") file: MultipartFile?
    ): String {
        mecanico.rutaImagen = file?.bytes
        mecanicoServicio.guardar(mecanico)
        return "redirect:/mecanicos"
    }

    @GetMapping("/mecanico/imagen/{id}")
    @ResponseBody
    fun verImagenMecanico(@PathVariable id: Int): ResponseEntity<ByteArray> {
        val imagen = mecanicoServicio.buscar(id)?.rutaImagen
        return if (imagen != null && imagen.isNotEmpty()) {
            ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imagen)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/mecanico/borrar/{id_mecanico}")
    fun borrarMecanico(@PathVariable id_mecanico: Int): String {
        mecanicoServicio.borrar(id_mecanico)
        return "redirect:/mecanicos"
    }

    @GetMapping("/mecanico/importar")
    fun importarMecanico(@Value("classpath:data/mecanicos.csv") archivo: Resource): String {
        for (mecanico in GestorCSV(archivo.filePath).leerCSV<Mecanico>()) {
            mecanicoServicio.guardar(mecanico)
        }
        return "redirect:/mecanicos"
    }
}