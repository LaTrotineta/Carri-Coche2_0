package com.github.La_Trotineta.Carri_Coche_2.repository

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Taller
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.stereotype.Repository
import java.nio.file.Path
import kotlin.collections.removeAll

@Repository
class TallerRepository(
    @Value("classpath:data/taller.csv") archivo: Resource
) {
    private val gestor: GestorCSV = GestorCSV(Path.of(archivo.uri))
    private val talleres: MutableList<Taller> = gestor.leerCSV<Taller>() as MutableList<Taller>

    fun leerTodosLosTalleres() : List<Taller> = talleres;
    fun buscarPorID (id : Int) : Taller? = talleres.find { it.id_taller == id }
    fun guardarTaller(taller : Taller) {
        val index = talleres.indexOfFirst { it.id_taller == taller.id_taller }
        if (index != -1) {
            talleres[index] = taller
        } else {
            talleres.add(taller.copy(id_taller = taller.id_taller))
        }
        gestor.escribirCSV<Taller>(talleres)
    }

    fun borrarPorId(id_taller : Int) {
        talleres.removeAll { it.id_taller == id_taller }
        gestor.escribirCSV<Taller>(talleres)

    }
}