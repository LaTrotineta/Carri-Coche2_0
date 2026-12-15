package com.github.La_Trotineta.Carri_Coche_2.service.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import com.github.La_Trotineta.Carri_Coche_2.repository.junfeng.CochesEscuderiaRepository
import org.springframework.stereotype.Service

@Service
class CocheEscuderiaService(
    private val cochesEscuderiaRepository: CochesEscuderiaRepository
) {
    fun listar(): List<CocheEscuderia> = cochesEscuderiaRepository.leerTodasCocheEscuderia()

    fun buscar(matricula: String, idEscuderia: Int): CocheEscuderia? =
        cochesEscuderiaRepository.buscarPorIDs(matricula, idEscuderia)

    fun guardar(cocheEscuderia: CocheEscuderia) {
        cochesEscuderiaRepository.guardarCocheEscuderia(cocheEscuderia)
    }

    fun borrar(matricula: String, idEscuderia: Int) {
        cochesEscuderiaRepository.borrarPorIDs(matricula, idEscuderia)
    }
}