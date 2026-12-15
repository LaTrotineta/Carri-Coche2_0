package com.github.La_Trotineta.Carri_Coche_2.service.alex

import com.github.La_Trotineta.Carri_Coche_2.dao.alex.GestorParticipacionDAO
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Participacion
import org.springframework.stereotype.Service

@Service
class ParticipacionService(
    private val participacionDAO: GestorParticipacionDAO
) {
    fun listar(): List<Participacion> = participacionDAO.listarParticipaciones()

    fun buscar(idCircuito: Int, idPiloto: Int): Participacion? =
        participacionDAO.consultarParticipacion(idCircuito, idPiloto)

    fun guardar(participacion: Participacion) {
        participacionDAO.registrarParticipacion(
            idCircuito = participacion.id_circuito,
            idPiloto = participacion.id_piloto,
            puntosObtenidos = participacion.puntos_obtenidos
        )
    }

    fun borrar(idCircuito: Int, idPiloto: Int) {
        participacionDAO.eliminarParticipacion(idCircuito, idPiloto)
    }
}