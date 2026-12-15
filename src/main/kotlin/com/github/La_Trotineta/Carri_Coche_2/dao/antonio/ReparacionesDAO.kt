package com.github.La_Trotineta.Carri_Coche_2.dao.antonio

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Estado
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types
import javax.sql.DataSource

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion
 */
@Repository
class ReparacionesDAO(private val dataSource: DataSource) {

    fun importarReparacionesCSVaBD(rutaCSV: Path = Path.of("datos/reparaciones.csv")) {
        val listaReparaciones = GestorCSV(rutaCSV).leerCSV<Reparacion>()

        if (listaReparaciones.isEmpty()) {
            println("No hay datos válidos en el CSV para importar.")
            return
        }

        val sql = """
            INSERT INTO reparacion (id_reparacion, matricula, descripcion, fecha_entrada, estado, coste_total)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT(id_reparacion) DO UPDATE SET
                matricula     = excluded.matricula,
                descripcion   = excluded.descripcion,
                fecha_entrada = excluded.fecha_entrada,
                estado        = excluded.estado,
                coste_total   = excluded.coste_total
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    for (r in listaReparaciones) {
                        pstmt.setInt(1, r.id_reparacion)
                        pstmt.setString(2, r.matricula)
                        pstmt.setString(3, r.descripcion)
                        pstmt.setString(4, r.fecha_entrada)
                        pstmt.setString(5, r.estado.toString())
                        pstmt.setDouble(6, r.coste_total)
                        pstmt.addBatch()
                    }
                    pstmt.executeBatch()
                }
                conn.commit()
                println("Se han importado ${listaReparaciones.size} reparaciones correctamente desde el CSV.")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al importar reparaciones a la BD (rollback realizado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun listarReparaciones(): List<Reparacion> {
        val lista = mutableListOf<Reparacion>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM reparacion").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Reparacion(
                                id_reparacion = rs.getInt("id_reparacion"),
                                matricula = rs.getString("matricula"),
                                descripcion = rs.getString("descripcion"),
                                fecha_entrada = rs.getString("fecha_entrada"),
                                estado = when(rs.getString("estado")) {
                                    "PENDIENTE" -> Estado.PENDIENTE
                                    "EN_CURSO" -> Estado.EN_CURSO
                                    "CANCELADA" -> Estado.CANCELADA
                                    "FINALIZADA" -> Estado.FINALIZADA
                                    else -> Estado.CANCELADA
                                },
                                coste_total = rs.getDouble("coste_total"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarReparacionPorId(id: Int): Reparacion? {
        var reparacion: Reparacion? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM reparacion WHERE id_reparacion = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        reparacion = Reparacion(
                            id_reparacion = rs.getInt("id_reparacion"),
                            matricula = rs.getString("matricula"),
                            descripcion = rs.getString("descripcion"),
                            fecha_entrada = rs.getString("fecha_entrada"),
                            estado = when(rs.getString("estado")) {
                                "PENDIENTE" -> Estado.PENDIENTE
                                "EN_CURSO" -> Estado.EN_CURSO
                                "CANCELADA" -> Estado.CANCELADA
                                "FINALIZADA" -> Estado.FINALIZADA
                                else -> Estado.CANCELADA
                            },
                            coste_total = rs.getDouble("coste_total"),
                            rutaImagen = rs.getBytes("imagen")
                        )
                    }
                }
            }
        }
        return reparacion
    }

    fun insertarReparacion(reparacion: Reparacion) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("""
            INSERT INTO reparacion (id_reparacion, matricula, descripcion, fecha_entrada, estado, coste_total, imagen)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(id_reparacion) DO UPDATE SET
                matricula     = excluded.matricula,
                descripcion   = excluded.descripcion,
                fecha_entrada = excluded.fecha_entrada,
                estado        = excluded.estado,
                coste_total   = excluded.coste_total
        """.trimIndent()
            ).use { pstmt ->
                pstmt.setInt(1, reparacion.id_reparacion)
                pstmt.setString(2, reparacion.matricula)
                pstmt.setString(3, reparacion.descripcion)
                pstmt.setString(4, reparacion.fecha_entrada)
                pstmt.setString(5, reparacion.estado.toString())
                pstmt.setDouble(6, reparacion.coste_total)
                pstmt.setBytes(7, reparacion.rutaImagen)
                pstmt.executeUpdate()
                println("Reparación para matrícula '${reparacion.matricula}' insertada con éxito.")
            }
        }
    }

    fun actualizarReparacion(reparacion: Reparacion) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE reparacion SET matricula = ?, descripcion = ?, fecha_entrada = ?, estado = ?, coste_total = ?, imagen = ? WHERE id_reparacion = ?"
            ).use { pstmt ->
                pstmt.setString(1, reparacion.matricula)
                pstmt.setString(2, reparacion.descripcion)
                pstmt.setString(3, reparacion.fecha_entrada)
                pstmt.setString(4, reparacion.estado.toString())
                pstmt.setDouble(5, reparacion.coste_total)
                if (reparacion.rutaImagen != null) {
                    pstmt.setBytes(6, reparacion.rutaImagen)
                } else {
                    pstmt.setNull(6, Types.BLOB)
                }
                pstmt.setInt(7, reparacion.id_reparacion)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Reparación con id=${reparacion.id_reparacion} actualizada con éxito.")
                } else {
                    println("No se encontró ninguna reparación con id=${reparacion.id_reparacion}.")
                }
            }
        }
    }

    fun eliminarReparacion(idReparacion: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement("DELETE FROM reparar WHERE id_reparacion = ?").use { pstmtRel ->
                    pstmtRel.setInt(1, idReparacion)
                    val relaciones = pstmtRel.executeUpdate()
                    if (relaciones > 0) {
                        println("Se han eliminado $relaciones registros de la tabla 'reparar'.")
                    }
                }

                conn.prepareStatement("DELETE FROM reparacion WHERE id_reparacion = ?").use { pstmtRep ->
                    pstmtRep.setInt(1, idReparacion)
                    val filas = pstmtRep.executeUpdate()
                    if (filas == 0) {
                        println("No se encontró ninguna reparación con id=$idReparacion.")
                    } else {
                        println("Reparación con id=$idReparacion eliminada correctamente.")
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar la reparación (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }
}