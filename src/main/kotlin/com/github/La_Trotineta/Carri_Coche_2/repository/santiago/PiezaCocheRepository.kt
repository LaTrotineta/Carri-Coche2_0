package com.github.La_Trotineta.Carri_Coche_2.repository.santiago

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorPiezaCocheDAO
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaCoche
import org.springframework.stereotype.Repository

@Repository
class PiezaCocheRepository(
    private val gestorPiezaCocheDAO: GestorPiezaCocheDAO
) {
    fun leerTodas(): List<PiezaCoche> = gestorPiezaCocheDAO.listarPiezasCoche()

    fun buscarPorId(idPieza: Int, matricula: String): PiezaCoche? =
        gestorPiezaCocheDAO.consultarPiezaCoche(idPieza, matricula)

    fun guardar(piezaCoche: PiezaCoche) {
        if (buscarPorId(piezaCoche.idPieza, piezaCoche.matricula) != null) {
            gestorPiezaCocheDAO.actualizarPiezaCoche(piezaCoche)
        } else {
            gestorPiezaCocheDAO.insertarPiezaCoche(piezaCoche)
        }
    }

    fun borrarPorId(idPieza: Int, matricula: String) {
        gestorPiezaCocheDAO.eliminarPiezaCoche(idPieza, matricula)
    }
}
