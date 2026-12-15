package com.github.La_Trotineta.Carri_Coche_2.repository.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.antonio.MecanicoDAO
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

@Repository
class MecanicoRepository(
    @Value("classpath:data/mecanicos.csv") archivo: Resource,
    private val gestorMecanicoDAO: MecanicoDAO
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val mecanicos = gestor.leerCSV<Mecanico>() as MutableList<Mecanico>

    fun leerTodasMecanicos(): MutableList<Mecanico> = mecanicos

    fun buscarPorID(id: Int): Mecanico? = mecanicos.find { it.id_mecanico == id }

    fun guardarMecanico(mecanico: Mecanico) {
        val index = mecanicos.indexOfFirst { it.id_mecanico == mecanico.id_mecanico }
        if (index != -1) {
            mecanicos[index] = mecanico
        } else {
            mecanicos.add(mecanico.copy(id_mecanico = mecanico.id_mecanico))
        }
        gestorMecanicoDAO.insertarMecanico(mecanico)
    }

    fun borrarPorId(id_mecanico: Int) {
        gestorMecanicoDAO.eliminarMecanico(id_mecanico)
        mecanicos.removeAll { it.id_mecanico == id_mecanico }
    }
}
