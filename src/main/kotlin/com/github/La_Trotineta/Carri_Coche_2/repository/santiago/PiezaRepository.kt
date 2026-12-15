package com.github.La_Trotineta.Carri_Coche_2.repository.santiago

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorPiezaDAO
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Pieza
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path


/**
 * @author Santiago Gonzalez Quijada
 * Entidad: PiezaRepository
 */
@Repository
class PiezaRepository(
    @Value("classpath:data/piezas.csv")  private val archivo: Resource,
    val gestorPiezaDAO : GestorPiezaDAO
) {

//    private val piezas: MutableList<Pieza> = gestor.leerCSV<Pieza>() as MutableList<Pieza>

    fun leerTodasLasPiezas(): List<Pieza>  {
        return gestorPiezaDAO.listarPiezas()
    }
    fun buscarPorID(id: Int): Pieza? = gestorPiezaDAO.consultarPiezaPorId(id)
    fun guardarPieza(pieza: Pieza) {
        val piezaEncontrada = buscarPorID(id = pieza.id_pieza)
        if (piezaEncontrada != null) {
            gestorPiezaDAO.actualizarPieza(pieza)
        } else {
            gestorPiezaDAO.insertarPieza(pieza)
        }
    }

    // ponytail: Path.of(archivo.uri) asume classpath explotado; en JAR habría que extraer el CSV a temp.
    fun importarCSV() = gestorPiezaDAO.importarCSV(Path.of(archivo.uri))

    fun borrarPorId(id_pieza: Int) {
        gestorPiezaDAO.eliminarPieza(id_pieza)
        gestorPiezaDAO.eliminarPiezaTallerPorPieza(id_pieza)

    }
}