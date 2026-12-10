package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.dao.GestorTallerDAO.consultarTallerPorId
import java.sql.SQLException
// Si conectarBD() esta en otro paquete, importala aqui, por ejemplo:
// import com.github.La_Trotineta.Carri_Coche_2.conectarBD

/**
 * Resultado de la consulta: nombre del taller, total de reparaciones
 * y la lista de descripciones de las reparaciones realizadas.
 */
data class ResumenTaller(
    val nombreTaller: String,
    val totalReparaciones: Int,
    val descripciones: List<String>
)

object ReparacionTallerDAO {

    fun asignarReparacion(idTaller: Int, idReparacion: Int): Boolean {
        val sql = "INSERT INTO reparacion_taller (id_reparacion, id_taller) VALUES (?, ?)"
        return try {
            conectarBD()?.use { con ->
                con.prepareStatement(sql).use { ps ->
                    ps.setInt(1, idReparacion)
                    ps.setInt(2, idTaller)
                    ps.executeUpdate() > 0
                }
            } ?: false
        } catch (e: SQLException) {
            e.printStackTrace()
            false
        }
    }

    fun listarReparacionesDeTaller(idTaller: Int): ResumenTaller? {
        val Taller = consultarTallerPorId(idTaller) ?: return null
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
            conectarBD()?.use { con ->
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
