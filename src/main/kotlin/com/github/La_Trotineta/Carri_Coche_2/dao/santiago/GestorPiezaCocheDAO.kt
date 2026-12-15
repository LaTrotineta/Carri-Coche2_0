package com.github.La_Trotineta.Carri_Coche_2.dao.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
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
}