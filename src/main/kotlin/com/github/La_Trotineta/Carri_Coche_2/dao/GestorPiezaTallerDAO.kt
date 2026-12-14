package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.model.Pieza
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

    private fun listarPiezasPorTaller(conn: Connection, idTaller: Int) : ListaPiezasPorTaller {
        val listaPiezas : MutableList<Pieza> = mutableListOf()
        var cantidad = 0;
        conn.prepareStatement("""
            SELECT p.*, p.nombre, pt.cantidad FROM pieza p INNER JOIN pieza_taller pt ON pt.id_pieza = p.id_pieza
            INNER JOIN taller t ON pt.id_taller = t.id_taller WHERE pt.id_taller = t.?
                """).use { stmt ->
            stmt.setInt(1, idTaller)
            stmt.executeQuery().use { rs ->
                while (rs.next()) {
                    val pieza = Pieza(
                        rs.getInt("p.id_pieza"),
                        rs.getString("p.nombre"),
                        rs.getString("p.fabricante"),
                        rs.getInt("p.stock"),
                        rs.getDouble("p.price"),
                        rs.getString("p.image")
                        )

                    cantidad = rs.getInt("pt.cantidad")
                }
            }
        }
        return ListaPiezasPorTaller(idTaller, cantidad, listaPiezas)
    }
}