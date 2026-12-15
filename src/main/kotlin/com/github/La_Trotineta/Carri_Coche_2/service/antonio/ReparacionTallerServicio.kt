package com.github.La_Trotineta.Carri_Coche_2.service.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.antonio.ReparacionTallerDAO
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.ReparacionTaller
import org.springframework.stereotype.Service

@Service
class ReparacionTallerServicio(
    private val reparacionTallerDAO: ReparacionTallerDAO
) {
    fun listar(): List<ReparacionTaller> = reparacionTallerDAO.listarAsignaciones()

    fun listarReparaciones(): List<Reparacion> = reparacionTallerDAO.listarReparacionesDisponibles()

    fun buscar(idReparacion: Int, idTaller: Int): ReparacionTaller? =
        reparacionTallerDAO.consultarAsignacion(idReparacion, idTaller)

    fun guardar(asignacion: ReparacionTaller) {
        reparacionTallerDAO.registrarAsignacion(
            idReparacion = asignacion.id_reparacion,
            idTaller = asignacion.id_taller,
            cantidad = asignacion.cantidad
        )
    }

    fun borrar(idReparacion: Int, idTaller: Int) {
        reparacionTallerDAO.eliminarAsignacion(idReparacion, idTaller)
    }
}