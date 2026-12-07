package com.github.La_Trotineta.Carri_Coche2_0.service


import com.github.La_Trotineta.Carri_Coche2_0.model.Circuito
import com.github.La_Trotineta.Carri_Coche2_0.repository.CircuitoRepository
import org.springframework.stereotype.Service

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos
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