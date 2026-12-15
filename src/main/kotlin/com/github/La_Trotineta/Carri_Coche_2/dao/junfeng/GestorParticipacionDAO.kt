package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Circuito
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Participacion
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto
import org.springframework.stereotype.Repository
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Alexander Juan Drago
 * Entidad: Circuito, Piloto y Participacion
 */
@Repository
class GestorParticipacionDAO(private val dataSource: DataSource) {

    fun listarParticipaciones(): List<Participacion> {
        val lista = mutableListOf<Participacion>()
        val sql = """
            SELECT p.id_circuito, p.id_piloto, p.puntos_obtenidos,
                   c.nombre AS nombre_circuito, c.pais, c.curvas, c.longitud, c.imagen AS img_circuito,
                   pi.nombre AS nombre_piloto, pi.escuderia, pi.nacionalidad, pi.puntos, pi.imagen AS img_piloto
            FROM participacion p
            INNER JOIN circuito c ON p.id_circuito = c.id_circuito
            INNER JOIN piloto pi ON p.id_piloto = pi.id_piloto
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
                        val piloto = Piloto(
                            id_piloto = rs.getInt("id_piloto"),
                            nombre = rs.getString("nombre_piloto"),
                            escuderia = rs.getString("escuderia"),
                            nacionalidad = rs.getString("nacionalidad"),
                            puntos = rs.getInt("puntos"),
                            rutaImagen = rs.getBytes("img_piloto")
                        )
                        lista.add(
                            Participacion(
                                id_circuito = rs.getInt("id_circuito"),
                                id_piloto = rs.getInt("id_piloto"),
                                puntos_obtenidos = rs.getInt("puntos_obtenidos"),
                                circuito = circuito,
                                piloto = piloto
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarParticipacion(idCircuito: Int, idPiloto: Int): Participacion? {
        var participacion: Participacion? = null
        val sql = """
            SELECT p.id_circuito, p.id_piloto, p.puntos_obtenidos,
                   c.nombre AS nombre_circuito, c.pais, c.curvas, c.longitud, c.imagen AS img_circuito,
                   pi.nombre AS nombre_piloto, pi.escuderia, pi.nacionalidad, pi.puntos, pi.imagen AS img_piloto
            FROM participacion p
            INNER JOIN circuito c ON p.id_circuito = c.id_circuito
            INNER JOIN piloto pi ON p.id_piloto = pi.id_piloto
            WHERE p.id_circuito = ? AND p.id_piloto = ?
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { pstmt ->
                pstmt.setInt(1, idCircuito)
                pstmt.setInt(2, idPiloto)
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
                        val piloto = Piloto(
                            id_piloto = rs.getInt("id_piloto"),
                            nombre = rs.getString("nombre_piloto"),
                            escuderia = rs.getString("escuderia"),
                            nacionalidad = rs.getString("nacionalidad"),
                            puntos = rs.getInt("puntos"),
                            rutaImagen = rs.getBytes("img_piloto")
                        )
                        participacion = Participacion(
                            id_circuito = rs.getInt("id_circuito"),
                            id_piloto = rs.getInt("id_piloto"),
                            puntos_obtenidos = rs.getInt("puntos_obtenidos"),
                            circuito = circuito,
                            piloto = piloto
                        )
                    }
                }
            }
        }
        return participacion
    }

    fun registrarParticipacion(idCircuito: Int, idPiloto: Int, puntosObtenidos: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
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

    fun eliminarParticipacion(idCircuito: Int, idPiloto: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                var puntosARestar = 0
                conn.prepareStatement(
                    "SELECT puntos_obtenidos FROM participacion WHERE id_circuito = ? AND id_piloto = ?"
                ).use { pstmt ->
                    pstmt.setInt(1, idCircuito)
                    pstmt.setInt(2, idPiloto)
                    pstmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            puntosARestar = rs.getInt("puntos_obtenidos")
                        }
                    }
                }

                conn.prepareStatement(
                    "DELETE FROM participacion WHERE id_circuito = ? AND id_piloto = ?"
                ).use { pstmt ->
                    pstmt.setInt(1, idCircuito)
                    pstmt.setInt(2, idPiloto)
                    val filas = pstmt.executeUpdate()
                    if (filas > 0 && puntosARestar > 0) {
                        conn.prepareStatement(
                            "UPDATE piloto SET puntos = MAX(0, puntos - ?) WHERE id_piloto = ?"
                        ).use { pstmtUpdate ->
                            pstmtUpdate.setInt(1, puntosARestar)
                            pstmtUpdate.setInt(2, idPiloto)
                            pstmtUpdate.executeUpdate()
                        }
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar la participación (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }
}