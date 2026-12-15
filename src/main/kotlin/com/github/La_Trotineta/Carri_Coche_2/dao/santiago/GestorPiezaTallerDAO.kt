package com.github.La_Trotineta.Carri_Coche_2.dao.santiago

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Pieza
import com.github.La_Trotineta.Carri_Coche_2.model.santiago.PiezaTaller
import org.springframework.stereotype.Repository
import java.sql.Connection
import javax.sql.DataSource
import kotlin.use

data class ListaPiezasPorTaller(
    val idTaller: Int,
    val cantidad: Int,
    val listaPiezas : List<Pieza>
);

@Repository
class GestorPiezaTallerDAO (private val dataSource: DataSource, private val gestorPiezaDAO: GestorPiezaDAO,
    private val gestorTallerDAO: GestorTallerDAO) {
    fun transaccionPiezasTaller(id_pieza: Int, id_taller: Int, cantidad: Int) {

        dataSource.connection.use { conn ->
            try {
                conn.autoCommit = false;
                gestorPiezaDAO.comprobarPiezaExistente(id_pieza)
                gestorTallerDAO.comprobarTallerExistente(id_taller)
                agregarPiezasTaller(conn, id_pieza, id_taller, cantidad)
                conn.commit()
                println("Transacción realizada con éxito.")
            } catch (e : Exception) {
                conn.rollback();
                println("Error al realizar la transaccion: ${e.message}")
            }

        } ?: println("No se pudo establecer la conexión.")
    }


    private fun agregarPiezasTaller(conn: Connection, idPieza: Int, idTaller: Int, cantidad: Int) {
        conn.prepareCall("{CALL sp_agregar_pieza_a_taller(?,?,?)}").use { call ->
            call.setInt(1, idPieza)
            call.setInt(2, idTaller)
            call.setInt(3, cantidad)

            call.executeQuery().use { rs ->
                while (rs.next()) {
                    println("\n **** " + rs.getString("mensaje"))
                }
            }
        }
    }

    fun listarRelaciones(): List<PiezaTaller> {
        val lista = mutableListOf<PiezaTaller>()
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT id_pieza, id_taller, cantidad FROM taller_pieza").use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        lista.add(PiezaTaller(rs.getInt("id_pieza"), rs.getInt("id_taller"), rs.getInt("cantidad")))
                    }
                }
            }
        }
        return lista
    }

    private fun listarPiezasPorTaller(conn: Connection, idTaller: Int) : ListaPiezasPorTaller {
        val listaPiezas : MutableList<Pieza> = mutableListOf()
        var cantidad = 0;
        conn.prepareStatement("""
            SELECT p.*, p.nombre, pt.cantidad FROM pieza p INNER JOIN pieza_taller pt ON pt.id_pieza = p.id_pieza
             WHERE pt.id_taller = ?
                """).use { stmt ->
            stmt.setInt(1, idTaller)
            stmt.executeQuery().use { rs ->
                while (rs.next()) {
                    val pieza = Pieza(
                        rs.getInt("id_pieza"),
                        rs.getString("nombre"),
                        rs.getString("fabricante"),
                        rs.getInt("stock"),
                        rs.getDouble("price"),
                        rs.getString("image")
                        )
                    listaPiezas.add(pieza)
                    cantidad = rs.getInt("cantidad")
                }
            }
        }
        return ListaPiezasPorTaller(idTaller, cantidad, listaPiezas)
    }

    fun listarPiezasTaller(): List<PiezaTaller> {
        val lista = mutableListOf<PiezaTaller>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM taller_pieza").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            PiezaTaller(
                                idPieza = rs.getInt("id_pieza"),
                                idTaller = rs.getInt("id_taller"),
                                cantidad = rs.getInt("cantidad")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarPiezaTaller(idPieza: Int, idTaller: Int): PiezaTaller? {
        var piezaTaller: PiezaTaller? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM taller_pieza WHERE id_pieza = ? AND id_taller = ?").use { pstmt ->
                pstmt.setInt(1, idPieza)
                pstmt.setInt(2, idTaller)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        piezaTaller = PiezaTaller(
                            idPieza = rs.getInt("id_pieza"),
                            idTaller = rs.getInt("id_taller"),
                            cantidad = rs.getInt("cantidad")
                        )
                    }
                }
            }
        }
        return piezaTaller
    }

    fun insertarPiezaTaller(piezaTaller: PiezaTaller) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO taller_pieza (id_taller, id_pieza, cantidad) VALUES (?, ?, ?)"
            ).use { pstmt ->
                pstmt.setInt(1, piezaTaller.idTaller)
                pstmt.setInt(2, piezaTaller.idPieza)
                pstmt.setInt(3, piezaTaller.cantidad)
                pstmt.executeUpdate()
                println("PiezaTaller '${piezaTaller.idPieza}/${piezaTaller.idTaller}' insertada con éxito.")
            }
        }
    }

    fun actualizarPiezaTaller(piezaTaller: PiezaTaller) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE taller_pieza SET cantidad = ? WHERE id_taller = ? AND id_pieza = ?"
            ).use { pstmt ->
                pstmt.setInt(1, piezaTaller.cantidad)
                pstmt.setInt(2, piezaTaller.idTaller)
                pstmt.setInt(3, piezaTaller.idPieza)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("PiezaTaller '${piezaTaller.idPieza}/${piezaTaller.idTaller}' actualizada con éxito.")
                } else {
                    println("No se encontró ninguna PiezaTaller con id=${piezaTaller.idPieza} e idTaller=${piezaTaller.idTaller}.")
                }
            }
        }
    }

    fun eliminarPiezaTaller(idPieza: Int, idTaller: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM taller_pieza WHERE id_taller = ? AND id_pieza = ?").use { pstmt ->
                pstmt.setInt(1, idTaller)
                pstmt.setInt(2, idPieza)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("PiezaTaller con id=$idPieza e idTaller=$idTaller eliminada correctamente.")
                } else {
                    println("No se encontró ninguna PiezaTaller con id=$idPieza e idTaller=$idTaller.")
                }
            }
        }
    }
}