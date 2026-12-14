package com.github.La_Trotineta.Carri_Coche_2.repository

import com.github.La_Trotineta.Carri_Coche_2.dao.GestorPilotoDAO
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Piloto
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
@Repository
class PilotoRepository(
    @Value("classpath:data/pilotos.csv") archivo: Resource,
    private val gestorPilotoDAO: GestorPilotoDAO
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val pilotos = gestor.leerCSV<Piloto>() as MutableList<Piloto>

    fun leerTodosPilotos(): MutableList<Piloto> = pilotos

    fun buscarPorID(id: Int): Piloto? = pilotos.find { it.id_piloto == id }

    fun guardarPiloto(piloto: Piloto) {
        val index = pilotos.indexOfFirst { it.id_piloto != null && it.id_piloto == piloto.id_piloto }
        if (index != -1) {
            // Se usa 'index' (posición en la lista), no el ID del piloto
            pilotos[index] = piloto
        } else {
            // Si id_piloto es null, se calcula el siguiente ID disponible automáticamente
            val nuevoId = piloto.id_piloto ?: ((pilotos.maxOfOrNull { it.id_piloto ?: 0 } ?: 0) + 1)
            pilotos.add(piloto.copy(id_piloto = nuevoId))
        }
        gestorPilotoDAO.insertarPiloto(piloto)
    }

    fun borrarPorId(id_piloto: Int) {
        pilotos.removeAll { it.id_piloto == id_piloto }
        gestorPilotoDAO.eliminarPiloto(id_piloto)
    }
}