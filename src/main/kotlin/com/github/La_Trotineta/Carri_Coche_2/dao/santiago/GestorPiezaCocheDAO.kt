package com.github.La_Trotineta.Carri_Coche_2.dao.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaCoche
import org.springframework.stereotype.Repository
import java.sql.Connection
import javax.sql.DataSource

data class ListaCochesPorPieza(
    val idPieza: Int,
    val cantidad: Int,
    val listaCoches: List<Coche>
)


@Repository
class GestorPiezaCocheDAO (val dataSource: DataSource) {
    private fun agregarCocheAPieza(matricula: String, pieza_id: Int) {
        val sql = """
            INSERT INTO pieza_coche (id_pieza, matricula, cantidad)
            VALUES (?, ?, 1)
            ON CONFLICT (id_pieza, matricula)
            DO UPDATE SET cantidad = pieza_coche.cantidad + 1
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setInt(1, pieza_id)
                ps.setString(2, matricula)
                ps.executeUpdate()
            }
        }
    }

    // ponytail: pieza_coche no tiene columna cantidad en la BD; cantidad se fija a 0. Si la añades, leerla aquí.
    fun listarRelaciones(): List<PiezaCoche> {
        val lista = mutableListOf<PiezaCoche>()
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT id_pieza, matricula FROM pieza_coche").use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        lista.add(PiezaCoche(rs.getInt("id_pieza"), rs.getString("matricula"), 0))
                    }
                }
            }
        }
        return lista
    }

    fun listarCochesPorPieza(piezaId: Int): ListaCochesPorPieza {
        return dataSource.connection.use { conn ->
            listarCochesPorPieza(conn, piezaId)
        }
    }

    private fun listarCochesPorPieza(conn: Connection, piezaId: Int): ListaCochesPorPieza {
        val listaCoches: MutableList<Coche> = mutableListOf()
        var cantidad = 0;
        conn.prepareStatement("""
        SELECT c.*, pc.cantidad
        FROM coche c
        INNER JOIN pieza_coche pc ON pc.matricula = c.matricula
        WHERE pc.id_pieza = ?
    """.trimIndent()).use { stmt ->
            stmt.setInt(1, piezaId)
            stmt.executeQuery().use { rs ->
                while (rs.next()) {
                    listaCoches.add(
                        Coche(
                            rs.getString("matricula"),
                            rs.getString("modelo"),
                            rs.getString("marca"),
                            rs.getInt("potencia"),
                            rs.getDouble("consumo"),
                            rs.getBytes("imagen")
                        )
                    )
                    cantidad = rs.getInt("cantidad")
                }
            }
        }

        return ListaCochesPorPieza(piezaId, cantidad, listaCoches)
    }

    fun listarPiezasCoche(): List<PiezaCoche> {
        val lista = mutableListOf<PiezaCoche>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM pieza_coche").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            PiezaCoche(
                                idPieza = rs.getInt("id_pieza"),
                                matricula = rs.getString("matricula"),
                                cantidad = rs.getInt("cantidad")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarPiezaCoche(idPieza: Int, matricula: String): PiezaCoche? {
        var piezaCoche: PiezaCoche? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM pieza_coche WHERE id_pieza = ? AND matricula = ?").use { pstmt ->
                pstmt.setInt(1, idPieza)
                pstmt.setString(2, matricula)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        piezaCoche = PiezaCoche(
                            idPieza = rs.getInt("id_pieza"),
                            matricula = rs.getString("matricula"),
                            cantidad = rs.getInt("cantidad")
                        )
                    }
                }
            }
        }
        return piezaCoche
    }

    fun insertarPiezaCoche(piezaCoche: PiezaCoche) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO pieza_coche (id_pieza, matricula, cantidad) VALUES (?, ?, ?)"
            ).use { pstmt ->
                pstmt.setInt(1, piezaCoche.idPieza)
                pstmt.setString(2, piezaCoche.matricula)
                pstmt.setInt(3, piezaCoche.cantidad)
                pstmt.executeUpdate()
                println("PiezaCoche '${piezaCoche.idPieza}/${piezaCoche.matricula}' insertada con éxito.")
            }
        }
    }

    fun actualizarPiezaCoche(piezaCoche: PiezaCoche) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE pieza_coche SET cantidad = ? WHERE id_pieza = ? AND matricula = ?"
            ).use { pstmt ->
                pstmt.setInt(1, piezaCoche.cantidad)
                pstmt.setInt(2, piezaCoche.idPieza)
                pstmt.setString(3, piezaCoche.matricula)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("PiezaCoche '${piezaCoche.idPieza}/${piezaCoche.matricula}' actualizada con éxito.")
                } else {
                    println("No se encontró ninguna PiezaCoche con id=${piezaCoche.idPieza} y matricula=${piezaCoche.matricula}.")
                }
            }
        }
    }

    fun eliminarPiezaCoche(idPieza: Int, matricula: String) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM pieza_coche WHERE id_pieza = ? AND matricula = ?").use { pstmt ->
                pstmt.setInt(1, idPieza)
                pstmt.setString(2, matricula)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("PiezaCoche con id=$idPieza y matricula=$matricula eliminada correctamente.")
                } else {
                    println("No se encontró ninguna PiezaCoche con id=$idPieza y matricula=$matricula.")
                }
            }
        }
    }
}