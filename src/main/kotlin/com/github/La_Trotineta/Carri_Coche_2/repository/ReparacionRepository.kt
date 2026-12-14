package com.github.La_Trotineta.Carri_Coche_2.repository

import com.github.La_Trotineta.Carri_Coche_2.dao.ReparacionesDAO
import com.github.La_Trotineta.Carri_Coche_2.model.Reparacion
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion
 */
@Repository
class ReparacionRepository(
    @Value("classpath:data/reparaciones.csv") archivo: Resource,
    private val gestorReparacionesDAO: ReparacionesDAO
) {

    fun leerTodasReparaciones(): List<Reparacion> = gestorReparacionesDAO.listarReparaciones()

    fun buscarPorID(id: Int): Reparacion? = gestorReparacionesDAO.consultarReparacionPorId(id)

    fun guardarReparacion(reparacion: Reparacion) {
        if (gestorReparacionesDAO.consultarReparacionPorId(reparacion.id_reparacion) != null) {
            gestorReparacionesDAO.actualizarReparacion(reparacion)
        } else {
            gestorReparacionesDAO.insertarReparacion(reparacion)
        }
    }

    fun borrarPorId(id_reparacion: Int) {
        gestorReparacionesDAO.eliminarReparacion(id_reparacion)
    }
}