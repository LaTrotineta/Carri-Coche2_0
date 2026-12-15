package com.github.La_Trotineta.Carri_Coche_2.repository.junfeng

import com.github.La_Trotineta.Carri_Coche_2.dao.junfeng.GestorCocheDAO
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Repository
class CocheRepository(
    @Value("classpath:data/coches.csv") archivo: Resource,
    private val gestorCocheDAO: GestorCocheDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val coches: MutableMap<String, Coche> = gestor.leerCSV<Coche>().associateBy { it.matricula } as MutableMap<String, Coche>

    fun leerTodosCoches(): List<Coche> = gestorCocheDAO.listarCoches()

    fun buscarPorMatricula(matricula: String): Coche? = gestorCocheDAO.consultarCochePorMatricula(matricula)

    fun guardarCoche(coche: Coche) {
        if (gestorCocheDAO.consultarCochePorMatricula(coche.matricula) != null) {
            gestorCocheDAO.actualizarCoche(coche)
        } else {
            gestorCocheDAO.insertarCoche(coche)
        }
    }

    fun borrarPorMatricula(coche: Coche) {
        gestorCocheDAO.eliminarCoche(coche)
    }
}