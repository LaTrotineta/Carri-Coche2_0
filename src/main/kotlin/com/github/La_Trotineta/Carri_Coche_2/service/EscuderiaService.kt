package com.github.La_Trotineta.Carri_Coche_2.service

import com.github.La_Trotineta.Carri_Coche_2.model.Coche;
import com.github.La_Trotineta.Carri_Coche_2.model.Escuderia
import com.github.La_Trotineta.Carri_Coche_2.repository.EscuderiaRepository
import org.springframework.stereotype.Service;

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Service
class EscuderiaService(private val repository: EscuderiaRepository) {

    fun listar(): List<Escuderia> = repository.leerTodosEscuderia()

    fun buscar(id: Int): Escuderia? = repository.buscarPorId(id)

    fun guardar(escuderia: Escuderia) = repository.guardarEscuderia(escuderia)

    fun borrar(id: Int) {
        repository.borrarPorId(id)
    }
}