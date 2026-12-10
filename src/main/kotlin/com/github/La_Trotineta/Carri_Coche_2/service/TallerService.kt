package com.github.La_Trotineta.Carri_Coche_2.service

import com.github.La_Trotineta.Carri_Coche_2.model.Pieza
import com.github.La_Trotineta.Carri_Coche_2.model.Taller
import com.github.La_Trotineta.Carri_Coche_2.repository.PiezaRepository
import com.github.La_Trotineta.Carri_Coche_2.repository.TallerRepository
import org.springframework.stereotype.Service

@Service
class TallerService (private val repository: TallerRepository){
    fun listar(): List<Taller> = repository.leerTodosLosTalleres()

    fun buscar(id: Int): Taller? = repository.buscarPorID(id);

    fun guardar(taller : Taller) = repository.guardarTaller(taller);

    fun borrar(id_taller: Int) = repository.borrarPorId(id_taller)
}