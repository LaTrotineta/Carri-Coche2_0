package com.github.La_Trotineta.Carri_Coche_2.service.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.antonio.RepararDAO
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparar
import org.springframework.stereotype.Service

@Service
class RepararService(
    private val repararDAO: RepararDAO
) {
    fun listar(): List<Reparar> = repararDAO.listarReparacionesMecanico()

    fun buscar(idReparacion: Int, idMecanico: Int): Reparar? =
        repararDAO.consultarReparar(idReparacion, idMecanico)

    fun guardar(reparar: Reparar) {
        repararDAO.registrarReparar(
            idReparacion = reparar.id_reparacion,
            idMecanico = reparar.id_mecanico,
            cantidad = reparar.cantidad
        )
    }

    fun borrar(idReparacion: Int, idMecanico: Int) {
        repararDAO.eliminarReparar(idReparacion, idMecanico)
    }
}