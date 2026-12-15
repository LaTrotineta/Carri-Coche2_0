package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Junfeng Wangli
 * Entidad: Coche, Escuderia y CocheEscuderia
 */
@Repository
class GestorCocheEscuderiaDAO(private val dataSource: DataSource) {

    fun listarCocheEscuderia(): List<CocheEscuderia> {
        val lista = mutableListOf<CocheEscuderia>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM coche_escuderia").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            CocheEscuderia(
                                matricula = rs.getString("matricula"),
                                idEscuderia = rs.getInt("id_escuderia"),
                                duracion = rs.getInt("duracion")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarCocheEscuderia(matricula: String, idEscuderia: Int): CocheEscuderia? {
        var cocheEscuderia: CocheEscuderia? = null

        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM coche_escuderia WHERE matricula = ? AND id_escuderia = ?").use { pstmt ->
                pstmt.setString(1, matricula.uppercase())
                pstmt.setInt(2, idEscuderia)
                pstmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        cocheEscuderia = CocheEscuderia(
                            matricula = rs.getString("matricula"),
                            idEscuderia = rs.getInt("id_escuderia"),
                            duracion = rs.getInt("duracion")
                        )
                    }
                }
            }
        }
        return cocheEscuderia
    }

    fun registrarCocheEscuderia(matricula: String, idEscuderia: Int, duracion: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                val existeCoche =
                    conn.prepareStatement("SELECT 1 FROM coche WHERE matricula = ?").use { pstmt ->
                        pstmt.setString(1, matricula)
                        pstmt.executeQuery().use { rs -> rs.next()}
                    }
                if (!existeCoche) {
                    println("Error operación cancelada: no existe ningún coche con ID $matricula.")
                    conn.rollback()
                    return
                }

                val existeEscuderia =
                    conn.prepareStatement("SELECT 1 FROM escuderia WHERE id_escuderia = ?").use { pstmt ->
                        pstmt.setInt(1, idEscuderia)
                        pstmt.executeQuery().use { rs -> rs.next() }
                    }
                if (!existeEscuderia) {
                    println("Error operación cancelada: no existe ningún escuderia con ID $idEscuderia.")
                    conn.rollback()
                    return
                }

                conn.prepareStatement(
                    "INSERT INTO coche_escuderia(matricula, id_escuderia, duracion) VALUES (?, ?, ?)"
                ).use { pstmt ->
                    pstmt.setString(1, matricula)
                    pstmt.setInt(2, idEscuderia)
                    pstmt.setInt(3, duracion)
                    pstmt.executeUpdate()
                }
                conn.commit()
                println("Transacción completada: asignación registrada ($duracion h para el mecánico ID $idEscuderia en el circuito ID $matricula).")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error durante la transacción (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun eliminarCocheEscuderia(matricula: String, idEscuderia: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "DELETE FROM mecanico_circuito WHERE id_circuito = ? AND id_mecanico = ?"
            ).use { pstmt ->
                pstmt.setString(1, matricula)
                pstmt.setInt(2, idEscuderia)
                pstmt.executeUpdate()
            }
        }
    }
}