package com.github.La_Trotineta.Carri_Coche_2.dao.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Estado
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparar
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparar
 */
@Repository
class RepararDAO(private val dataSource: DataSource) {

    fun listarReparacionesMecanico(): List<Reparar> {
        val lista = mutableListOf<Reparar>()
        val sql = """
            SELECT r.id_reparacion, r.id_mecanico, r.cantidad,
                   rep.matricula, rep.descripcion, rep.fecha_entrada, rep.estado, rep.coste_total, rep.imagen AS img_reparacion,
                   m.nombre AS nombre_mecanico, m.especialidad, m.experiencia, m.tarifa_hora, m.imagen AS img_mecanico
            FROM reparar r
            INNER JOIN reparacion rep ON r.id_reparacion = rep.id_reparacion
            INNER JOIN mecanico m ON r.id_mecanico = m.id_mecanico
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        val reparacion = Reparacion(
                            id_reparacion = rs.getInt("id_reparacion"),
                            matricula = rs.getString("matricula"),
                            descripcion = rs.getString("descripcion"),
                            fecha_entrada = rs.getString("fecha_entrada"),
                            estado = mapearEstado(rs.getString("estado")),
                            coste_total = rs.getDouble("coste_total"),
                            rutaImagen = rs.getBytes("img_reparacion")
                        )
                        val mecanico = Mecanico(
                            id_mecanico = rs.getInt("id_mecanico"),
                            nombre = rs.getString("nombre_mecanico"),
                            especialidad = rs.getString("especialidad"),
                            experiencia = rs.getInt("experiencia"),
                            tarifaHora = rs.getDouble("tarifa_hora"),
                            rutaImagen = rs.getBytes("img_mecanico")
                        )
                        lista.add(
                            Reparar(
                                id_reparacion = rs.getInt("id_reparacion"),
                                id_mecanico = rs.getInt("id_mecanico"),
                                cantidad = rs.getInt("cantidad"),
                                reparacion = reparacion,
                                mecanico = mecanico
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarReparar(idReparacion: Int, idMecanico: Int): Reparar? {
        var item: Reparar? = null
        val sql = """
            SELECT r.id_reparacion, r.id_mecanico, r.cantidad,
                   rep.matricula, rep.descripcion, rep.fecha_entrada, rep.estado, rep.coste_total, rep.imagen AS img_reparacion,
                   m.nombre AS nombre_mecanico, m.especialidad, m.experiencia, m.tarifa_hora, m.imagen AS img_mecanico
            FROM reparar r
            INNER JOIN reparacion rep ON r.id_reparacion = rep.id_reparacion
            INNER JOIN mecanico m ON r.id_mecanico = m.id_mecanico
            WHERE r.id_reparacion = ? AND r.id_mecanico = ?
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setInt(1, idReparacion)
                pstmt.setInt(2, idMecanico)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        val reparacion = Reparacion(
                            id_reparacion = rs.getInt("id_reparacion"),
                            matricula = rs.getString("matricula"),
                            descripcion = rs.getString("descripcion"),
                            fecha_entrada = rs.getString("fecha_entrada"),
                            estado = mapearEstado(rs.getString("estado")),
                            coste_total = rs.getDouble("coste_total"),
                            rutaImagen = rs.getBytes("img_reparacion")
                        )
                        val mecanico = Mecanico(
                            id_mecanico = rs.getInt("id_mecanico"),
                            nombre = rs.getString("nombre_mecanico"),
                            especialidad = rs.getString("especialidad"),
                            experiencia = rs.getInt("experiencia"),
                            tarifaHora = rs.getDouble("tarifa_hora"),
                            rutaImagen = rs.getBytes("img_mecanico")
                        )
                        item = Reparar(
                            id_reparacion = rs.getInt("id_reparacion"),
                            id_mecanico = rs.getInt("id_mecanico"),
                            cantidad = rs.getInt("cantidad"),
                            reparacion = reparacion,
                            mecanico = mecanico
                        )
                    }
                }
            }
        }
        return item
    }

    fun registrarReparar(idReparacion: Int, idMecanico: Int, cantidad: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                val existeReparacion =
                    conn.prepareStatement("SELECT 1 FROM reparacion WHERE id_reparacion = ?").use { pstmt ->
                        pstmt.setInt(1, idReparacion)
                        pstmt.executeQuery().use { rs -> rs.next() }
                    }
                if (!existeReparacion) {
                    println("Error operación cancelada: no existe ninguna reparación con ID $idReparacion.")
                    conn.rollback()
                    return
                }

                val existeMecanico =
                    conn.prepareStatement("SELECT 1 FROM mecanico WHERE id_mecanico = ?").use { pstmt ->
                        pstmt.setInt(1, idMecanico)
                        pstmt.executeQuery().use { rs -> rs.next() }
                    }
                if (!existeMecanico) {
                    println("Error operación cancelada: no existe ningún mecánico con ID $idMecanico.")
                    conn.rollback()
                    return
                }

                conn.prepareStatement(
                    """
                    INSERT INTO reparar(id_reparacion, id_mecanico, cantidad)
                    VALUES (?, ?, ?)
                    ON CONFLICT(id_reparacion, id_mecanico) DO UPDATE SET
                        cantidad = excluded.cantidad
                    """.trimIndent()
                ).use { pstmt ->
                    pstmt.setInt(1, idReparacion)
                    pstmt.setInt(2, idMecanico)
                    pstmt.setInt(3, cantidad)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Relación registrada: reparación ID $idReparacion con mecánico ID $idMecanico (cantidad=$cantidad).")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al registrar relación en 'reparar' (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun eliminarReparar(idReparacion: Int, idMecanico: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(
                    "DELETE FROM reparar WHERE id_reparacion = ? AND id_mecanico = ?"
                ).use { pstmt ->
                    pstmt.setInt(1, idReparacion)
                    pstmt.setInt(2, idMecanico)
                    pstmt.executeUpdate()
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar relación en 'reparar' (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    private fun mapearEstado(valor: String?): Estado = when (valor) {
        "PENDIENTE" -> Estado.PENDIENTE
        "EN_CURSO", "EN CURSO" -> Estado.EN_CURSO
        "FINALIZADA" -> Estado.FINALIZADA
        "CANCELADA" -> Estado.CANCELADA
        else -> Estado.PENDIENTE
    }
}