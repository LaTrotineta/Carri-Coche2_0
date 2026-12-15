package com.github.La_Trotineta.Carri_Coche_2.service.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CochePiloto
import com.github.La_Trotineta.Carri_Coche_2.repository.junfeng.CochesPilotosRepository
import org.springframework.stereotype.Service

/**
 * @author Junfeng
 * Entidad: CochePiloto
 */
@Service
class CochesPilotosService(
    private val cochesPilotosRepository: CochesPilotosRepository
) {
    fun listar(): List<CochePiloto> = cochesPilotosRepository.leerTodasCochePiloto()

    fun buscar(matricula: String, idPiloto: Int): CochePiloto? =
        cochesPilotosRepository.buscarPorIDs(matricula, idPiloto)

    fun guardar(cochePiloto: CochePiloto) {
        cochesPilotosRepository.guardarCochePiloto(cochePiloto)
    }

    fun borrar(matricula: String, idPiloto: Int) {
        cochesPilotosRepository.borrarPorIDs(matricula, idPiloto)
    }
}
