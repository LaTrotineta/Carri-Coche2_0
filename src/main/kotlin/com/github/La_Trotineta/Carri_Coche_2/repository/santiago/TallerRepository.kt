package com.github.La_Trotineta.Carri_Coche_2.repository.santiago

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorTallerDAO
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Taller
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

@Repository
class TallerRepository(
    @Value("classpath:data/taller.csv")  private val archivo: Resource,
    val gestorTallerDAO : GestorTallerDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val talleres: MutableList<Taller> = gestor.leerCSV<Taller>() as MutableList<Taller>

    fun leerTodosLosTalleres(): List<Taller> {
        return gestorTallerDAO.listarTalleres()
    }
    fun buscarPorID(id: Int): Taller? = gestorTallerDAO.consultarTallerPorId(id)
    fun guardarTaller(taller: Taller) {
        val tallerEncontrado = gestorTallerDAO.consultarTallerPorId(taller.id_taller)
        if (tallerEncontrado != null) {
            gestorTallerDAO.actualizarTaller(taller)
        } else {
            gestorTallerDAO.insertarTaller(taller)
        }
    }

    // ponytail: Path.of(archivo.uri) asume classpath explotado; en JAR habría que extraer el CSV a temp.
    fun importarCSV() = gestorTallerDAO.importarCSV(Path.of(archivo.uri))

    fun borrarPorId(id_taller: Int) {
        gestorTallerDAO.eliminarTaller(id_taller)
        gestorTallerDAO.eliminarPiezaTallerPorTaller(id_taller)
    }
}