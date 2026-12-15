package com.github.La_Trotineta.Carri_Coche_2.repository.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.antonio.ReparacionDAO
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import org.springframework.stereotype.Repository

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion
 */
@Repository
class ReparacionRepository(
    private val gestorReparacionDAO: ReparacionDAO
) {
    fun leerTodasReparaciones(): List<Reparacion> = gestorReparacionDAO.listarReparaciones()

    fun buscarPorID(id: Int): Reparacion? = gestorReparacionDAO.consultarReparacionPorId(id)

    fun guardarReparacion(reparacion: Reparacion) {
        if (gestorReparacionDAO.consultarReparacionPorId(reparacion.id_reparacion) != null) {
            gestorReparacionDAO.actualizarReparacion(reparacion)
        } else {
            gestorReparacionDAO.insertarReparacion(reparacion)
        }
    }

    fun borrarPorId(id_reparacion: Int) {
        gestorReparacionDAO.eliminarReparacion(id_reparacion)
    }
}