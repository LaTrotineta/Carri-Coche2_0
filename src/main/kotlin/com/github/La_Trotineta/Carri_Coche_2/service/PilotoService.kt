package com.github.La_Trotineta.Carri_Coche_2.service

import com.github.La_Trotineta.Carri_Coche_2.model.Circuito
import com.github.La_Trotineta.Carri_Coche_2.model.Piloto
import com.github.La_Trotineta.Carri_Coche_2.repository.CircuitoRepository
import com.github.La_Trotineta.Carri_Coche_2.repository.PilotoRepository
import org.springframework.stereotype.Service


/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
@Service
class PilotoService(private val repository: PilotoRepository) {
    fun listar(): List<Piloto> = repository.leerTodosPilotos()

    fun buscar(id: Int): Piloto? = repository.buscarPorID(id)

    fun guardar(piloto: Piloto) = repository.guardarPiloto(piloto)

    fun borrar(id_piloto: Int) {
        repository.borrarPorId(id_piloto)
    }
}