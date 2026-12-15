package com.github.La_Trotineta.Carri_Coche_2.dao.alex

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Circuito
import com.github.La_Trotineta.Carri_Coche_2.model.alex.MecanicoCircuito
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Alexander Juan Drago
 * Entidad: Circuito, Mecanico y MecanicoCircuito
 */
@Repository
class GestorMecanicoCircuitoDAO(private val dataSource: DataSource) {

    fun listarMecanicosDisponibles(): List<Mecanico> {
        val lista = mutableListOf<Mecanico>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT id_mecanico, nombre, especialidad, experiencia, tarifa_hora FROM mecanico").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Mecanico(
                                id_mecanico = rs.getInt("id_mecanico"),
                                nombre = rs.getString("nombre"),
                                especialidad = rs.getString("especialidad"),
                                experiencia = rs.getInt("experiencia"),
                                tarifaHora = rs.getDouble("tarifa_hora")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun listarAsignaciones(): List<MecanicoCircuito> {
        val lista = mutableListOf<MecanicoCircuito>()
        val sql = """
            SELECT mc.id_circuito, mc.id_mecanico, mc.horas_trabajadas,
                   c.nombre AS nombre_circuito, c.pais, c.curvas, c.longitud, c.imagen AS img_circuito,
                   m.nombre AS nombre_mecanico, m.especialidad, m.experiencia, m.tarifa_hora
            FROM mecanico_circuito mc
            INNER JOIN circuito c ON mc.id_circuito = c.id_circuito
            INNER JOIN mecanico m ON mc.id_mecanico = m.id_mecanico
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        val circuito = Circuito(
                            id_circuito = rs.getInt("id_circuito"),
                            nombre = rs.getString("nombre_circuito"),
                            pais = rs.getString("pais"),
                            curvas = rs.getInt("curvas"),
                            longitud = rs.getDouble("longitud"),
                            rutaImagen = rs.getBytes("img_circuito")
                        )
                        val mecanico = Mecanico(
                            id_mecanico = rs.getInt("id_mecanico"),
                            nombre = rs.getString("nombre_mecanico"),
                            especialidad = rs.getString("especialidad"),
                            experiencia = rs.getInt("experiencia"),
                            tarifaHora = rs.getDouble("tarifa_hora")
                        )
                        lista.add(
                            MecanicoCircuito(
                                id_circuito = rs.getInt("id_circuito"),
                                id_mecanico = rs.getInt("id_mecanico"),
                                horas_trabajadas = rs.getInt("horas_trabajadas"),
                                circuito = circuito,
                                mecanico = mecanico
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarAsignacion(idCircuito: Int, idMecanico: Int): MecanicoCircuito? {
        var asignacion: MecanicoCircuito? = null
        val sql = """
            SELECT mc.id_circuito, mc.id_mecanico, mc.horas_trabajadas,
                   c.nombre AS nombre_circuito, c.pais, c.curvas, c.longitud, c.imagen AS img_circuito,
                   m.nombre AS nombre_mecanico, m.especialidad, m.experiencia, m.tarifa_hora
            FROM mecanico_circuito mc
            INNER JOIN circuito c ON mc.id_circuito = c.id_circuito
            INNER JOIN mecanico m ON mc.id_mecanico = m.id_mecanico
            WHERE mc.id_circuito = ? AND mc.id_mecanico = ?
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setInt(1, idCircuito)
                pstmt.setInt(2, idMecanico)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        val circuito = Circuito(
                            id_circuito = rs.getInt("id_circuito"),
                            nombre = rs.getString("nombre_circuito"),
                            pais = rs.getString("pais"),
                            curvas = rs.getInt("curvas"),
                            longitud = rs.getDouble("longitud"),
                            rutaImagen = rs.getBytes("img_circuito")
                        )
                        val mecanico = Mecanico(
                            id_mecanico = rs.getInt("id_mecanico"),
                            nombre = rs.getString("nombre_mecanico"),
                            especialidad = rs.getString("especialidad"),
                            experiencia = rs.getInt("experiencia"),
                            tarifaHora = rs.getDouble("tarifa_hora")
                        )
                        asignacion = MecanicoCircuito(
                            id_circuito = rs.getInt("id_circuito"),
                            id_mecanico = rs.getInt("id_mecanico"),
                            horas_trabajadas = rs.getInt("horas_trabajadas"),
                            circuito = circuito,
                            mecanico = mecanico
                        )
                    }
                }
            }
        }
        return asignacion
    }

    fun registrarAsignacion(idCircuito: Int, idMecanico: Int, horasTrabajadas: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                // 1. Verificar que existe el circuito
                val existeCircuito =
                    conn.prepareStatement("SELECT 1 FROM circuito WHERE id_circuito = ?").use { pstmt ->
                        pstmt.setInt(1, idCircuito)
                        pstmt.executeQuery().use { rs -> rs.next() }
                    }
                if (!existeCircuito) {
                    println("Error operación cancelada: no existe ningún circuito con ID $idCircuito.")
                    conn.rollback()
                    return
                }

                // 2. Verificar que existe el mecánico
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

                // 3. Insertar la relación en la tabla intermedia
                conn.prepareStatement(
                    "INSERT INTO mecanico_circuito(id_circuito, id_mecanico, horas_trabajadas) VALUES (?, ?, ?)"
                ).use { pstmt ->
                    pstmt.setInt(1, idCircuito)
                    pstmt.setInt(2, idMecanico)
                    pstmt.setInt(3, horasTrabajadas)
                    pstmt.executeUpdate()
                }
                conn.commit()
                println("Transacción completada: asignación registrada ($horasTrabajadas h para el mecánico ID $idMecanico en el circuito ID $idCircuito).")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error durante la transacción (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun eliminarAsignacion(idCircuito: Int, idMecanico: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "DELETE FROM mecanico_circuito WHERE id_circuito = ? AND id_mecanico = ?"
            ).use { pstmt ->
                pstmt.setInt(1, idCircuito)
                pstmt.setInt(2, idMecanico)
                pstmt.executeUpdate()
            }
        }
    }
}