package com.github.La_Trotineta.Carri_Coche_2.service.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Pieza
import com.github.La_Trotineta.Carri_Coche_2.repository.santiago.PiezaRepository
import org.springframework.stereotype.Service

/**
 * @author Santiago Gonzalez Quijada
 * Entidad: PiezaService
 */
@Service
class PiezaService(private val repository: PiezaRepository) {
    fun listar(): List<Pieza> = repository.leerTodasLasPiezas()

    fun buscar(id: Int): Pieza? = repository.buscarPorID(id)

    fun guardar(pieza: Pieza) = repository.guardarPieza(pieza)

    fun borrar(id_pieza: Int) = repository.borrarPorId(id_pieza)

    fun importarCSV() = repository.importarCSV()
}