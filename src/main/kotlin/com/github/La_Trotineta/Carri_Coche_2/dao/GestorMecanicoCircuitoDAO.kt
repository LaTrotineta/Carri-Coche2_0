package com.github.La_Trotineta.Carri_Coche_2.dao

import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
@Repository
class GestorMecanicoCircuitoDAO(private val dataSource: DataSource) {

    fun registrarAsignacion(idCircuito: Int, idMecanico: Int, horasTrabajadas: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                // 1. Verificar que existe el circuito
                val existeCircuito =
                    conn.prepareStatement("SELECT 1 FROM circuitos WHERE id_circuito = ?").use { pstmt ->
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
                    conn.prepareStatement("SELECT 1 FROM mecanicos WHERE id_mecanico = ?").use { pstmt ->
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

                // 4. (Opcional) Actualizar algún campo en la tabla mecanicos, igual que en piloto
                /*
                conn.prepareStatement(
                    "UPDATE mecanicos SET experiencia = experiencia + ? WHERE id_mecanico = ?"
                ).use { pstmt ->
                    pstmt.setInt(1, horasTrabajadas)
                    pstmt.setInt(2, idMecanico)
                    pstmt.executeUpdate()
                }
                */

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
}