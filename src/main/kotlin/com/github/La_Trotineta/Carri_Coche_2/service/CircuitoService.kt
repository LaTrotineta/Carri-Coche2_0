package com.github.La_Trotineta.Carri_Coche_2.service


import com.github.La_Trotineta.Carri_Coche_2.model.Circuito
import com.github.La_Trotineta.Carri_Coche_2.repository.CircuitoRepository
import org.springframework.stereotype.Service

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
@Service
class CircuitoService(private val repository: CircuitoRepository) {

    fun listar(): List<Circuito> = repository.leerTodosCircuitos()

    fun buscar(id: Int): Circuito? = repository.buscarPorID(id)

    fun guardar(circuito: Circuito) = repository.guardarCircuito(circuito)

    fun borrar(id_circuito: Int) {
        repository.borrarPorId(id_circuito)
    }
}