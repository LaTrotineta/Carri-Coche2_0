package gestor

import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/*
@author Alexander Juan
Entidad: Circuito, Piloto y Participacion
*/
@Repository
class GestorParticipacionDAO(private val dataSource: DataSource) {

    fun registrarParticipacion(idCircuito: Int, idPiloto: Int, puntosObtenidos: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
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

                val existePiloto = conn.prepareStatement("SELECT 1 FROM piloto WHERE id_piloto = ?").use { pstmt ->
                    pstmt.setInt(1, idPiloto)
                    pstmt.executeQuery().use { rs -> rs.next() }
                }
                if (!existePiloto) {
                    println("Error operación cancelada: no existe ningún piloto con ID $idPiloto.")
                    conn.rollback()
                    return
                }

                conn.prepareStatement(
                    "INSERT INTO participacion(id_circuito, id_piloto, puntos_obtenidos) VALUES (?, ?, ?)"
                ).use { pstmt ->
                    pstmt.setInt(1, idCircuito)
                    pstmt.setInt(2, idPiloto)
                    pstmt.setInt(3, puntosObtenidos)
                    pstmt.executeUpdate()
                }

                conn.prepareStatement(
                    "UPDATE piloto SET puntos = puntos + ? WHERE id_piloto = ?"
                ).use { pstmt ->
                    pstmt.setInt(1, puntosObtenidos)
                    pstmt.setInt(2, idPiloto)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Transacción completada: participación registrada (+$puntosObtenidos pts para el piloto ID $idPiloto).")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error durante la transacción (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }
}