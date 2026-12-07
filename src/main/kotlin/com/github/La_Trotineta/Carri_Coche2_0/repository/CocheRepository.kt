package com.github.La_Trotineta.Carri_Coche2_0.repository

import com.github.La_Trotineta.Carri_Coche2_0.model.Coche
import com.github.La_Trotineta.Carri_Coche2_0.gestor.GestorCSV
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Repository
class CocheRepository(
    @Value("classpath:data/coches.csv") archivo: Resource
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val coches: MutableMap<String, Coche> = gestor.leerCSV<Coche>().associateBy { it.matricula } as MutableMap<String, Coche>

    fun leerTodosCoches(): List<Coche> = coches.values.toList()

    fun buscarPorMatricula(matricula: String): Coche? = coches[matricula]

    fun guardarCoche(coche: Coche) {
        coches[coche.matricula] = coche
        gestor.escribirCSV<Coche>(coches.values.toList())
    }

    fun borrarPorMatricula(matricula: String) {
        coches.remove(matricula)
        gestor.escribirCSV(coches.values.toList())
    }
}