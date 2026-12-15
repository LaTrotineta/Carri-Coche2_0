package com.github.La_Trotineta.Carri_Coche_2.service.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaTaller
import com.github.La_Trotineta.Carri_Coche_2.repository.santiago.PiezaTallerRepository
import org.springframework.stereotype.Service

@Service
class PiezaTallerService(private val repository: PiezaTallerRepository) {
    fun listar(): List<PiezaTaller> = repository.leerTodas()

    fun buscar(idPieza: Int, idTaller: Int): PiezaTaller? = repository.buscarPorId(idPieza, idTaller)

    fun guardar(piezaTaller: PiezaTaller) = repository.guardar(piezaTaller)

    fun borrar(idPieza: Int, idTaller: Int) = repository.borrarPorId(idPieza, idTaller)
}
