package com.github.La_Trotineta.Carri_Coche_2.service.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.repository.antonio.ReparacionRepository
import org.springframework.stereotype.Service

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacions
 *
 * */

@Service
class ReparacionServicio(private val repository: ReparacionRepository) {

    fun listar(): List<Reparacion> = repository.leerTodasReparacions()

    fun buscar(id: Int): Reparacion? = repository.buscarPorID(id)

    fun guardar(reparacion: Reparacion) = repository.guardarReparacion(reparacion)

    fun borrar(id_reparacion: Int) {
        repository.borrarPorId(id_reparacion)
    }

}