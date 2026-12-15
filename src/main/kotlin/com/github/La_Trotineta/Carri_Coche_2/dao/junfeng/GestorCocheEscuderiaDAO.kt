package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.CocheEscuderia
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Junfeng Wangli
 * Entidad: Coche, Escuderia y CocheEscuderia
 */
@Repository
class GestorCocheEscuderiaDAO(private val dataSource: DataSource) {

    private val sqlBase = """
        SELECT ce.matricula, ce.id_escuderia, ce.duracion,
               c.modelo, c.marca, c.potencia, c.consumo, c.imagen AS img_coche,
               e.nombre AS nombre_escuderia, e.pais, e.anio_fundacion, e.presupuesto, e.imagen AS img_escuderia
        FROM coche_escuderia ce
        INNER JOIN coche c ON ce.matricula = c.matricula
        INNER JOIN escuderia e ON ce.id_escuderia = e.id_escuderia
    """.trimIndent()

    private fun mapear(rs: ResultSet): CocheEscuderia {
        val coche = Coche(
            matricula = rs.getString("matricula"),
            modelo = rs.getString("modelo"),
            marca = rs.getString("marca"),
            potencia = rs.getInt("potencia"),
            consumo = rs.getDouble("consumo"),
            rutaImagen = rs.getBytes("img_coche")
        )
        val escuderia = Escuderia(
            idEscuderia = rs.getInt("id_escuderia"),
            nombre = rs.getString("nombre_escuderia"),
            pais = rs.getString("pais"),
            anioFundacion = rs.getInt("anio_fundacion"),
            presupuesto = rs.getDouble("presupuesto"),
            rutaImagen = rs.getBytes("img_escuderia")
        )
        return CocheEscuderia(
            matricula = rs.getString("matricula"),
            idEscuderia = rs.getInt("id_escuderia"),
            duracion = rs.getInt("duracion"),
            coche = coche,
            escuderia = escuderia
        )
    }

    fun listarCocheEscuderia(): List<CocheEscuderia> {
        val lista = mutableListOf<CocheEscuderia>()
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

    fun consultarCocheEscuderia(matricula: String, idEscuderia: Int): CocheEscuderia? {
        var resultado: CocheEscuderia? = null
        val sql = "$sqlBase WHERE ce.matricula = ? AND ce.id_escuderia = ?"
        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setString(1, matricula)
                pstmt.setInt(2, idEscuderia)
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
     * Registra la relación coche-escudería. Si ya existía, actualiza la duración.
     * Comprueba antes que existan el coche y la escudería.
     */
    fun registrarCocheEscuderia(matricula: String, idEscuderia: Int, duracion: Int) {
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

                val existeEscuderia = conn.prepareStatement("SELECT 1 FROM escuderia WHERE id_escuderia = ?").use { pstmt ->
                    pstmt.setInt(1, idEscuderia)
                    pstmt.executeQuery().use { rs -> rs.next() }
                }
                if (!existeEscuderia) {
                    println("Error operación cancelada: no existe ninguna escudería con ID $idEscuderia.")
                    conn.rollback()
                    return
                }

                conn.prepareStatement(
                    """
                    INSERT INTO coche_escuderia(matricula, id_escuderia, duracion) VALUES (?, ?, ?)
                    ON CONFLICT(matricula, id_escuderia) DO UPDATE SET duracion = excluded.duracion
                    """.trimIndent()
                ).use { pstmt ->
                    pstmt.setString(1, matricula)
                    pstmt.setInt(2, idEscuderia)
                    pstmt.setInt(3, duracion)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Transacción completada: relación coche $matricula - escudería $idEscuderia registrada (duración $duracion).")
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
                "DELETE FROM coche_escuderia WHERE matricula = ? AND id_escuderia = ?"
            ).use { pstmt ->
                pstmt.setString(1, matricula)
                pstmt.setInt(2, idEscuderia)
                pstmt.executeUpdate()
            }
        }
    }
}
