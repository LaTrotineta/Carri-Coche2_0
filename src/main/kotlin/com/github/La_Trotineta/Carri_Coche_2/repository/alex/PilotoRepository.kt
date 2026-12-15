package com.github.La_Trotineta.Carri_Coche_2.repository.alex

import com.github.La_Trotineta.Carri_Coche_2.dao.alex.GestorPilotoDAO
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository

/**
 * @author Alexander Juan Drago
 * Entidad: Circuitos, Piloto
 */
@Repository
class PilotoRepository(
    @Value("classpath:data/pilotos.csv") archivo: Resource,
    private val gestorPilotoDAO: GestorPilotoDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val pilotos = gestor.leerCSV<Piloto>() as MutableList<Piloto>

    fun leerTodosPilotos(): List<Piloto> = gestorPilotoDAO.listarPilotos()

    fun buscarPorID(id: Int): Piloto? = gestorPilotoDAO.consultarPilotoPorId(id)

    fun guardarPiloto(piloto: Piloto) {
        if (piloto.id_piloto != null && gestorPilotoDAO.consultarPilotoPorId(piloto.id_piloto) != null) {
            gestorPilotoDAO.actualizarPiloto(piloto)
        } else {
            gestorPilotoDAO.insertarPiloto(piloto)
        }
    }

    fun borrarPorId(id_piloto: Int) {
        gestorPilotoDAO.eliminarPiloto(id_piloto)
    }
}