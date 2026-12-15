package com.github.La_Trotineta.Carri_Coche_2.dao.antonio

import com.github.La_Trotineta.Carri_Coche_2.dao.santiago.GestorTallerDAO
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

data class ResumenTaller(
    val nombreTaller: String,
    val totalReparaciones: Int,
    val descripciones: List<String>
)

@Repository
class ReparacionTallerDAO(private val dataSource: DataSource, private val gestorTallerDAO: GestorTallerDAO) {

    fun asignarReparacion(idTaller: Int, idReparacion: Int): Boolean {
        val sql = "INSERT INTO reparacion_taller (id_reparacion, id_taller) VALUES (?, ?)"
        return try {
            dataSource.connection.use { con ->
                con.prepareStatement(sql).use { ps ->
                    ps.setInt(1, idReparacion)
                    ps.setInt(2, idTaller)
                    ps.executeUpdate() > 0
                }
            }
        } catch (e: SQLException) {
            e.printStackTrace()
            false
        }
    }

    fun listarReparacionesDeTaller(idTaller: Int): ResumenTaller? {
        val Taller = gestorTallerDAO.consultarTallerPorId(idTaller) ?: return null
        val idTaller = Taller.id_taller
        val nombreTaller = Taller.nombre

        val sql = """
            SELECT t.nombre,
                   r.descripcion,
                   (SELECT COUNT(*)
                      FROM reparacion_taller rt2
                     WHERE rt2.id_taller = t.id_taller) AS total
              FROM talleres t
              LEFT JOIN reparacion_taller rt ON rt.id_taller = t.id_taller
              LEFT JOIN reparacion r         ON r.id_reparacion = rt.id_reparacion
             WHERE t.id_taller = ?
        """.trimIndent()

        return try {
            dataSource.connection.use { con ->
                con.prepareStatement(sql).use { ps ->
                    ps.setInt(1, idTaller)
                    ps.executeQuery().use { rs ->
                        var nombre = nombreTaller
                        var total = 0
                        val descripciones = mutableListOf<String>()

                        while (rs.next()) {
                            nombre = rs.getString("nombre")
                            total = rs.getInt("total")
                            rs.getString("descripcion")?.let { descripciones.add(it) }
                        }
                        ResumenTaller(nombre, total, descripciones)
                    }
                }
            }
        } catch (e: SQLException) {
            e.printStackTrace()
            null
        }
    }
}
