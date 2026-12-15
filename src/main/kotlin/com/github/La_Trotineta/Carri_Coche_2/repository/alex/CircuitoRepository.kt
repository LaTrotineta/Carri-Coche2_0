package com.github.La_Trotineta.Carri_Coche_2.repository.alex

import com.github.La_Trotineta.Carri_Coche_2.dao.alex.GestorCircuitoDAO
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Circuito
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository

/**
 * @author Alexander Juan Drago
 * Entidad: Circuitos, Piloto
 */
@Repository
class CircuitoRepository(
    @Value("classpath:data/circuitos.csv") archivo: Resource,
    private val gestorCircuitoDAO: GestorCircuitoDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val circuitos = gestor.leerCSV<Circuito>() as MutableList<Circuito>

    fun leerTodosCircuitos(): List<Circuito> = gestorCircuitoDAO.listarCircuitos()

    fun buscarPorID(id: Int): Circuito? = gestorCircuitoDAO.consultarCircuitoPorId(id)

    fun guardarCircuito(circuito: Circuito) {
        if (circuito.id_circuito != null && gestorCircuitoDAO.consultarCircuitoPorId(circuito.id_circuito) != null) {
            gestorCircuitoDAO.actualizarCircuito(circuito)
        } else {
            gestorCircuitoDAO.insertarCircuito(circuito)
        }
    }

    fun borrarPorId(id_circuito: Int) {
        gestorCircuitoDAO.eliminarCircuito(id_circuito)
    }
}