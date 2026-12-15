package com.github.La_Trotineta.Carri_Coche_2.repository.santiago

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorPiezaTallerDAO
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaTaller
import org.springframework.stereotype.Repository

@Repository
class PiezaTallerRepository(
    private val gestorPiezaTallerDAO: GestorPiezaTallerDAO
) {
    fun leerTodas(): List<PiezaTaller> = gestorPiezaTallerDAO.listarPiezasTaller()

    fun buscarPorId(idPieza: Int, idTaller: Int): PiezaTaller? =
        gestorPiezaTallerDAO.consultarPiezaTaller(idPieza, idTaller)

    fun guardar(piezaTaller: PiezaTaller) {
        if (buscarPorId(piezaTaller.idPieza, piezaTaller.idTaller) != null) {
            gestorPiezaTallerDAO.actualizarPiezaTaller(piezaTaller)
        } else {
            gestorPiezaTallerDAO.insertarPiezaTaller(piezaTaller)
        }
    }

    fun borrarPorId(idPieza: Int, idTaller: Int) {
        gestorPiezaTallerDAO.eliminarPiezaTaller(idPieza, idTaller)
    }
}
