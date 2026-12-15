package com.github.La_Trotineta.Carri_Coche_2.repository.junfeng

import com.github.La_Trotineta.Carri_Coche_2.dao.junfeng.GestorCocheEscuderiaDAO
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import org.springframework.stereotype.Repository

/**
 *
 * @author Junfeng Wangli
 * Entidad: Coches Escuderia
 *
 * */

@Repository
class CochesEscuderiaRepository(
    private val gestorCocheEscuderiaDAO: GestorCocheEscuderiaDAO
) {
    fun leerTodasCocheEscuderia(): List<CocheEscuderia> = gestorCocheEscuderiaDAO.listarCocheEscuderia()

    fun buscarPorIDs(matricula: String, idEscuderia: Int): CocheEscuderia? = gestorCocheEscuderiaDAO.listarCocheEscuderia().find { it.matricula == matricula && it.idEscuderia == idEscuderia }

    fun guardarCocheEscuderia(cocheEscuderia: CocheEscuderia) {
        gestorCocheEscuderiaDAO.registrarCocheEscuderia(cocheEscuderia.matricula, cocheEscuderia.idEscuderia, cocheEscuderia.duracion)
    }

    fun borrarPorIDs(matricula: String, idEscuderia: Int) {
        gestorCocheEscuderiaDAO.eliminarCocheEscuderia(matricula, idEscuderia)
    }
}
