package com.github.La_Trotineta.Carri_Coche_2.repository

import com.github.La_Trotineta.Carri_Coche_2.dao.GestorCircuitoDAO
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Circuito
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
@Repository
class CircuitoRepository(
    @Value("classpath:data/circuitos.csv") archivo: Resource,
    private val gestorCircuitoDao: GestorCircuitoDAO
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val circuitos = gestor.leerCSV<Circuito>() as MutableList<Circuito>

    fun leerTodosCircuitos(): MutableList<Circuito> = circuitos

    fun buscarPorID(id: Int): Circuito? = circuitos.find { it.id_circuito == id }

    fun guardarCircuito(circuito: Circuito) {
        val index = circuitos.indexOfFirst { it.id_circuito == circuito.id_circuito }
        if (index != -1) {
            circuitos[circuito.id_circuito] = circuito
        } else {
            circuitos.add(circuito.copy(id_circuito = circuito.id_circuito))
        }
        gestorCircuitoDao.insertarCircuito(circuito)
    }

    fun borrarPorId(id_circuito: Int) {
        circuitos.removeAll { it.id_circuito == id_circuito }
        gestorCircuitoDao.eliminarCircuito(id_circuito)
    }
}