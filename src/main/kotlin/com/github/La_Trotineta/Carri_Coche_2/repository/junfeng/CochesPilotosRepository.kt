package com.github.La_Trotineta.Carri_Coche_2.repository.junfeng

import com.github.La_Trotineta.Carri_Coche_2.dao.junfeng.GestorCochePilotoDAO
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CochePiloto
import org.springframework.stereotype.Repository

/**
 *
 * @author Junfeng Wangli
 * Entidad: Coches Pilotos
 *
 * */

@Repository
class CochesPilotosRepository(
    private val gestorCochePilotoDAO: GestorCochePilotoDAO
) {
    fun leerTodasCochePiloto(): List<CochePiloto> = gestorCochePilotoDAO.listarCochePilotos()

    fun buscarPorIDs(matricula: String, idPiloto: Int): CochePiloto? =
        gestorCochePilotoDAO.consultarCochePiloto(matricula, idPiloto)

    fun guardarCochePiloto(cochePiloto: CochePiloto) {
        gestorCochePilotoDAO.registrarCochePiloto(cochePiloto.matricula, cochePiloto.idPiloto, cochePiloto.cantidad)
    }

    fun borrarPorIDs(matricula: String, idPiloto: Int) {
        gestorCochePilotoDAO.eliminarCochePiloto(matricula, idPiloto)
    }
}
