package com.github.La_Trotineta.Carri_Coche_2.repository.junfeng

import com.github.La_Trotineta.Carri_Coche_2.dao.junfeng.GestorEscuderiaDAO
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path

/**
 * @author Junfeng
 * Entidad: Coche
 */
@Repository
class EscuderiaRepository(
    @Value("classpath:data/coches.csv") archivo: Resource,
    private val gestorEscuderiaDAO: GestorEscuderiaDAO
) {
//    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
//    private val escuderias: MutableMap<Int?, Escuderia> = gestor.leerCSV<Escuderia>().associateBy { it.idEscuderia } as MutableMap<Int?, Escuderia>

    fun leerTodosEscuderia(): List<Escuderia> = gestorEscuderiaDAO.listarEscuderias()

    fun buscarPorId(id: Int): Escuderia? = gestorEscuderiaDAO.consultarEscuderiaPorId(id)

    fun guardarEscuderia(escuderia: Escuderia) {
        if (gestorEscuderiaDAO.consultarEscuderiaPorId(escuderia.idEscuderia) != null) {
            gestorEscuderiaDAO.actualizarEscuderia(escuderia)
        } else {
            gestorEscuderiaDAO.insertarEscuderia(escuderia)
        }
    }

    fun borrarPorId(escuderia: Escuderia) {
        gestorEscuderiaDAO.eliminarEscuderia(escuderia)
    }
}