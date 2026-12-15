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
//    @Value("classpath:data/mecanicos.csv") archivo: Resource,
    private val gestorMecanicoDAO: MecanicoDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val mecanicos = gestor.leerCSV<Mecanico>() as MutableList<Mecanico>

    fun leerTodasMecanicos(): List<Mecanico> = gestorMecanicoDAO.listarMecanicos()

    fun buscarPorID(id: Int): Mecanico? = gestorMecanicoDAO.listarMecanicos().find { it.id_mecanico == id }

    fun guardarMecanico(mecanico: Mecanico) {
        if (gestorMecanicoDAO.consultarMecanicoPorId(mecanico.id_mecanico) != null) {
            gestorMecanicoDAO.actualizarMecanico(mecanico)
        } else {
            gestorMecanicoDAO.insertarMecanico(mecanico)
        }
    }

    fun borrarPorId(id_mecanico: Int) {
        gestorMecanicoDAO.eliminarMecanico(id_mecanico)
    }
}
