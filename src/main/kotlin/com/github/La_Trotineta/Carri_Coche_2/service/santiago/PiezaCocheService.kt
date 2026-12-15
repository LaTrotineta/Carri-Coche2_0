package com.github.La_Trotineta.Carri_Coche_2.service.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaCoche
import com.github.La_Trotineta.Carri_Coche_2.repository.santiago.PiezaCocheRepository
import org.springframework.stereotype.Service

@Service
class PiezaCocheService(private val repository: PiezaCocheRepository) {
    fun listar(): List<PiezaCoche> = repository.leerTodas()

    fun buscar(idPieza: Int, matricula: String): PiezaCoche? = repository.buscarPorId(idPieza, matricula)

    fun guardar(piezaCoche: PiezaCoche) = repository.guardar(piezaCoche)

    fun borrar(idPieza: Int, matricula: String) = repository.borrarPorId(idPieza, matricula)
}
