package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Pieza
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.Connection
import javax.sql.DataSource

@Repository
class GestorPiezaDAO(private val dataSource: DataSource) {
    fun importarCSV() {
        val lista = GestorCSV(Path.of("datos/piezas.csv")).leerCSV<Pieza>();
        dataSource.connection.use { conn ->
            lista.forEach { pieza ->
                conn.prepareStatement("INSERT INTO pieza (nombre, fabricante, stock, precio) VALUES (?,?,?,?)")
                    .use { stmt ->
                        stmt.setString(1, pieza.nombre)
                        stmt.setString(2, pieza.fabricante)
                        stmt.setInt(3, pieza.stock)
                        stmt.setDouble(4, pieza.precio)
                        stmt.executeUpdate();
                    }
            }
        }
        println("CSV importado con exito")
    }
    fun listarPiezas(): List<Pieza> {
        val lista = mutableListOf<Pieza>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM pieza").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Pieza(
                                id_pieza = rs.getInt("id_pieza"),
                                nombre = rs.getString("nombre"),
                                fabricante = rs.getString("fabricante"),
                                stock = rs.getInt("stock"),
                                precio = rs.getDouble("precio")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarPiezaPorId(id: Int): Pieza? {
        var pieza: Pieza? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM pieza WHERE id_pieza = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        pieza = Pieza(
                            id_pieza = rs.getInt("id_pieza"),
                            nombre = rs.getString("nombre"),
                            fabricante = rs.getString("fabricante"),
                            stock = rs.getInt("stock"),
                            precio = rs.getDouble("precio")
                        )
                    }
                }
            }
        }
        return pieza
    }

    fun comprobarPiezaExistente(idPieza: Int) {
        dataSource.connection.prepareStatement(
            "SELECT 1 FROM pieza WHERE id_pieza = ?"
        ).use { stmt ->
            stmt.setInt(1, idPieza)
            stmt.executeQuery().use { rs ->
                if (!rs.next()) {
                    throw IllegalArgumentException(
                        "La pieza con id $idPieza no existe."
                    )
                }
            }
        }
    }


    fun insertarPieza(pieza: Pieza) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO pieza (nombre, fabricante, stock, precio) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, pieza.nombre)
                pstmt.setString(2, pieza.fabricante)
                pstmt.setInt(3, pieza.stock)
                pstmt.setDouble(4, pieza.precio)
                pstmt.executeUpdate()
                println("Pieza '${pieza.nombre}' insertada con éxito.")
            }
        }
    }

    fun actualizarPieza(pieza: Pieza) {
        if (pieza.id_pieza == null) {
            println("No se puede actualizar una peiza sin id.")
            return
        }
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE pieza SET nombre = ?, fabricante = ?, stock = ?, precio = ? WHERE id_pieza = ?"
            ).use { pstmt ->
                pstmt.setString(1, pieza.nombre)
                pstmt.setString(2, pieza.fabricante)
                pstmt.setInt(3, pieza.stock)
                pstmt.setDouble(4, pieza.precio)
                pstmt.setInt(5, pieza.id_pieza)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Pieza con id=${pieza.id_pieza} actualizada con éxito.")
                } else {
                    println("No se encontró ninguna pieza con id=${pieza.id_pieza}.")
                }
            }
        }
    }

    fun eliminarPieza(id: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM pieza WHERE id_pieza = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Pieza con id=$id eliminada correctamente.")
                } else {
                    println("No se encontró ninguna pieza con id=$id.")
                }
            }

            eliminarPiezaTallerPorPieza(conn, id);
        }
    }

    fun eliminarPiezaTallerPorPieza(conn: Connection, idPieza: Int) {
        var idPiezaRS : Int? = null;

        conn.prepareStatement("SELECT id_pieza FROM taller_pieza WHERE id_pieza = ?").use { stmt ->
            stmt.setInt(1, idPieza)
            stmt.executeQuery().use { rs ->
                if (rs.next()) {
                    idPiezaRS = rs.getInt(1)
                }
            }
        }

        if (idPiezaRS != null) {
            conn.prepareStatement("DELETE FROM taller_pieza WHERE id_pieza = ?").use { stmt ->
                stmt.setInt(1, idPieza)
                stmt.executeUpdate()
            }
        }
    }

}