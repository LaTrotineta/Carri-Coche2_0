package com.github.La_Trotineta.Carri_Coche_2.service.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import com.github.La_Trotineta.Carri_Coche_2.repository.antonio.MecanicoRepository
import org.springframework.stereotype.Service

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

@Service
class MecanicoServicio(private val repository: MecanicoRepository) {

    fun listar(): List<Mecanico> = repository.leerTodasMecanicos()

    fun buscar(id: Int): Mecanico? = repository.buscarPorID(id)

    fun guardar(mecanico: Mecanico) = repository.guardarMecanico(mecanico)

    fun borrar(id_mecanico: Int) {
        repository.borrarPorId(id_mecanico)
    }

}