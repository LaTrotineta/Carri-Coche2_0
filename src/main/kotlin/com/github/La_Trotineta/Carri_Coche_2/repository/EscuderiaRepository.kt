package com.github.La_Trotineta.Carri_Coche_2.repository

import com.github.La_Trotineta.Carri_Coche_2.model.Coche
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Escuderia
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Repository
class EscuderiaRepository(
    @Value("classpath:data/coches.csv") archivo: Resource
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val escuderias: MutableMap<Int?, Escuderia> = gestor.leerCSV<Escuderia>().associateBy { it.idEscuderia } as MutableMap<Int?, Escuderia>

    fun leerTodosEscuderia(): List<Escuderia> = escuderias.values.toList()

    fun buscarPorId(id: Int): Escuderia? = escuderias[id]

    fun guardarEscuderia(escuderia: Escuderia) {
        escuderias[escuderia.idEscuderia] = escuderia
        gestor.escribirCSV<Escuderia>(escuderias.values.toList())
    }

    fun borrarPorId(id: Int) {
        escuderias.remove(id)
        gestor.escribirCSV(escuderias.values.toList())
    }
}