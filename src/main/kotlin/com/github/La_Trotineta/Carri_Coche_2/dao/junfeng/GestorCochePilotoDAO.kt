package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CochePiloto
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Junfeng Wangli
 * Entidad: Coche, Piloto y CochePiloto
 */
@Repository
class GestorCochePilotoDAO(private val dataSource: DataSource) {

    private val sqlBase = """
        SELECT cp.matricula, cp.id_piloto, cp.cantidad,
               c.modelo, c.marca, c.potencia, c.consumo, c.imagen AS img_coche,
               pi.nombre AS nombre_piloto, pi.escuderia, pi.nacionalidad, pi.puntos, pi.imagen AS img_piloto
        FROM coche_pilotos cp
        INNER JOIN coche c ON cp.matricula = c.matricula
        INNER JOIN piloto pi ON cp.id_piloto = pi.id_piloto
    """.trimIndent()

    private fun mapear(rs: ResultSet): CochePiloto {
        val coche = Coche(
            matricula = rs.getString("matricula"),
            modelo = rs.getString("modelo"),
            marca = rs.getString("marca"),
            potencia = rs.getInt("potencia"),
            consumo = rs.getDouble("consumo"),
            rutaImagen = rs.getBytes("img_coche")
        )
        val piloto = Piloto(
            id_piloto = rs.getInt("id_piloto"),
            nombre = rs.getString("nombre_piloto"),
            escuderia = rs.getString("escuderia"),
            nacionalidad = rs.getString("nacionalidad"),
            puntos = rs.getInt("puntos"),
            rutaImagen = rs.getBytes("img_piloto")
        )
        return CochePiloto(
            matricula = rs.getString("matricula"),
            idPiloto = rs.getInt("id_piloto"),
            cantidad = rs.getInt("cantidad"),
            coche = coche,
            piloto = piloto
        )
    }

    fun listarCochePilotos(): List<CochePiloto> {
        val lista = mutableListOf<CochePiloto>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sqlBase).use { rs ->
                    while (rs.next()) {
                        lista.add(mapear(rs))
                    }
                }
            }
        }
        return lista
    }

    fun consultarCochePiloto(matricula: String, idPiloto: Int): CochePiloto? {
        var resultado: CochePiloto? = null
        val sql = "$sqlBase WHERE cp.matricula = ? AND cp.id_piloto = ?"
        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setString(1, matricula)
                pstmt.setInt(2, idPiloto)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        resultado = mapear(rs)
                    }
                }
            }
        }
        return resultado
    }

    /**
     * Registra la relación coche-piloto. Si ya existía, actualiza la cantidad.
     * Comprueba antes que existan el coche y el piloto.
     */
    fun registrarCochePiloto(matricula: String, idPiloto: Int, cantidad: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                val existeCoche = conn.prepareStatement("SELECT 1 FROM coche WHERE matricula = ?").use { pstmt ->
                    pstmt.setString(1, matricula)
                    pstmt.executeQuery().use { rs -> rs.next() }
                }
                if (!existeCoche) {
                    println("Error operación cancelada: no existe ningún coche con matrícula $matricula.")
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
                    """
                    INSERT INTO coche_pilotos(matricula, id_piloto, cantidad) VALUES (?, ?, ?)
                    ON CONFLICT(matricula, id_piloto) DO UPDATE SET cantidad = excluded.cantidad
                    """.trimIndent()
                ).use { pstmt ->
                    pstmt.setString(1, matricula)
                    pstmt.setInt(2, idPiloto)
                    pstmt.setInt(3, cantidad)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Transacción completada: relación coche $matricula - piloto $idPiloto registrada (cantidad $cantidad).")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error durante la transacción (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun eliminarCochePiloto(matricula: String, idPiloto: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "DELETE FROM coche_pilotos WHERE matricula = ? AND id_piloto = ?"
            ).use { pstmt ->
                pstmt.setString(1, matricula)
                pstmt.setInt(2, idPiloto)
                pstmt.executeUpdate()
            }
        }
    }
}
