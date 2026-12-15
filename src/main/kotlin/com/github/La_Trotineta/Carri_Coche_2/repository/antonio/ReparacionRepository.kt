package com.github.La_Trotineta.Carri_Coche_2.repository.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.antonio.ReparacionesDAO
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacions
 *
 * */

@Repository
class ReparacionRepository(
    @Value("classpath:data/reparaciones.csv") archivo: Resource,
    private val gestorReparacionesDAO: ReparacionesDAO
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val reparaciones = gestor.leerCSV<Reparacion>() as MutableList<Reparacion>

    fun leerTodasReparacions(): MutableList<Reparacion> = reparaciones

    fun buscarPorID(id: Int): Reparacion? = reparaciones.find { it.id_reparacion == id }

    fun guardarReparacion(reparacion: Reparacion) {
        val index = reparaciones.indexOfFirst { it.id_reparacion == reparacion.id_reparacion }
        if (index != -1) {
            reparaciones[index] = reparacion
        } else {
            reparaciones.add(reparacion.copy(id_reparacion = reparacion.id_reparacion))
        }
        gestorReparacionesDAO.insertarReparacion(reparacion)
    }

    fun borrarPorId(id_reparacion: Int) {
        gestorReparacionesDAO.eliminarReparacion(id_reparacion)
        reparaciones.removeAll { it.id_reparacion == id_reparacion }
    }

}
