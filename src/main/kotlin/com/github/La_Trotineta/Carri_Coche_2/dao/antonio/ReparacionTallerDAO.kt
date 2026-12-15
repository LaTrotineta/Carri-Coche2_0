package com.github.La_Trotineta.Carri_Coche_2.dao.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Estado
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.ReparacionTaller
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Taller
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion, Taller y ReparacionTaller
 */
@Repository
class ReparacionTallerDAO(private val dataSource: DataSource) {

    fun listarReparacionesDisponibles(): List<Reparacion> {
        val lista = mutableListOf<Reparacion>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT id_reparacion, matricula, descripcion, fecha_entrada, estado, coste_total FROM reparacion").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Reparacion(
                                id_reparacion = rs.getInt("id_reparacion"),
                                matricula = rs.getString("matricula"),
                                descripcion = rs.getString("descripcion"),
                                fecha_entrada = rs.getString("fecha_entrada"),
                                estado = Estado.entries.find { it.name == rs.getString("estado") } ?: Estado.PENDIENTE,
                                coste_total = rs.getDouble("coste_total")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun listarAsignaciones(): List<ReparacionTaller> {
        val lista = mutableListOf<ReparacionTaller>()
        val sql = """
            SELECT rt.id_reparacion, rt.id_taller, rt.cantidad,
                   r.matricula, r.descripcion, r.fecha_entrada, r.estado, r.coste_total, r.imagen AS img_reparacion,
                   t.nombre AS nombre_taller, t.ciudad, t.propietario, t.precio_reparacion
            FROM reparacion_taller rt
            INNER JOIN reparacion r ON rt.id_reparacion = r.id_reparacion
            INNER JOIN taller t ON rt.id_taller = t.id_taller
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
                            estado = Estado.entries.find { it.name == rs.getString("estado") } ?: Estado.PENDIENTE,
                            coste_total = rs.getDouble("coste_total"),
                            rutaImagen = rs.getBytes("img_reparacion")
                        )
                        val taller = Taller(
                            id_taller = rs.getInt("id_taller"),
                            nombre = rs.getString("nombre_taller"),
                            ciudad = rs.getString("ciudad"),
                            propietario = rs.getString("propietario"),
                            precioReparacion = rs.getDouble("precio_reparacion")
                        )
                        lista.add(
                            ReparacionTaller(
                                id_reparacion = rs.getInt("id_reparacion"),
                                id_taller = rs.getInt("id_taller"),
                                cantidad = rs.getInt("cantidad"),
                                reparacion = reparacion,
                                taller = taller
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarAsignacion(idReparacion: Int, idTaller: Int): ReparacionTaller? {
        var asignacion: ReparacionTaller? = null
        val sql = """
            SELECT rt.id_reparacion, rt.id_taller, rt.cantidad,
                   r.matricula, r.descripcion, r.fecha_entrada, r.estado, r.coste_total, r.imagen AS img_reparacion,
                   t.nombre AS nombre_taller, t.ciudad, t.propietario, t.precio_reparacion
            FROM reparacion_taller rt
            INNER JOIN reparacion r ON rt.id_reparacion = r.id_reparacion
            INNER JOIN taller t ON rt.id_taller = t.id_taller
            WHERE rt.id_reparacion = ? AND rt.id_taller = ?
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setInt(1, idReparacion)
                pstmt.setInt(2, idTaller)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        val reparacion = Reparacion(
                            id_reparacion = rs.getInt("id_reparacion"),
                            matricula = rs.getString("matricula"),
                            descripcion = rs.getString("descripcion"),
                            fecha_entrada = rs.getString("fecha_entrada"),
                            estado = Estado.entries.find { it.name == rs.getString("estado") } ?: Estado.PENDIENTE,
                            coste_total = rs.getDouble("coste_total"),
                            rutaImagen = rs.getBytes("img_reparacion")
                        )
                        val taller = Taller(
                            id_taller = rs.getInt("id_taller"),
                            nombre = rs.getString("nombre_taller"),
                            ciudad = rs.getString("ciudad"),
                            propietario = rs.getString("propietario"),
                            precioReparacion = rs.getDouble("precio_reparacion")
                        )
                        asignacion = ReparacionTaller(
                            id_reparacion = rs.getInt("id_reparacion"),
                            id_taller = rs.getInt("id_taller"),
                            cantidad = rs.getInt("cantidad"),
                            reparacion = reparacion,
                            taller = taller
                        )
                    }
                }
            }
        }
        return asignacion
    }

    fun registrarAsignacion(idReparacion: Int, idTaller: Int, cantidad: Int) {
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

                val existeTaller =
                    conn.prepareStatement("SELECT 1 FROM taller WHERE id_taller = ?").use { pstmt ->
                        pstmt.setInt(1, idTaller)
                        pstmt.executeQuery().use { rs -> rs.next() }
                    }
                if (!existeTaller) {
                    println("Error operación cancelada: no existe ningún taller con ID $idTaller.")
                    conn.rollback()
                    return
                }

                conn.prepareStatement(
                    """
                    INSERT INTO reparacion_taller(id_reparacion, id_taller, cantidad)
                    VALUES (?, ?, ?)
                    ON CONFLICT(id_reparacion, id_taller) DO UPDATE SET
                        cantidad = excluded.cantidad
                    """.trimIndent()
                ).use { pstmt ->
                    pstmt.setInt(1, idReparacion)
                    pstmt.setInt(2, idTaller)
                    pstmt.setInt(3, cantidad)
                    pstmt.executeUpdate()
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error durante la transacción (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun eliminarAsignacion(idReparacion: Int, idTaller: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "DELETE FROM reparacion_taller WHERE id_reparacion = ? AND id_taller = ?"
            ).use { pstmt ->
                pstmt.setInt(1, idReparacion)
                pstmt.setInt(2, idTaller)
                pstmt.executeUpdate()
            }
        }
    }
}