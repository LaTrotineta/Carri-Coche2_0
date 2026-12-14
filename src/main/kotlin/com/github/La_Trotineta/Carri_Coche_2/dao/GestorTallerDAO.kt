package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Taller
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.Connection
import javax.sql.DataSource

@Repository
class GestorTallerDAO(private val dataSource: DataSource) {
    fun importarCSV() {
        val lista = GestorCSV(Path.of("datos/taller.csv")).leerCSV<Taller>();
        dataSource.connection.use { conn ->
            lista.forEach { taller ->
                conn.prepareStatement("INSERT INTO taller (nombre, ciudad, propietario, precio_reparacion) VALUES (?,?,?,?)")
                    .use { stmt ->
                        stmt.setString(1, taller.nombre)
                        stmt.setString(2, taller.ciudad)
                        stmt.setString(3, taller.propietario)
                        stmt.setDouble(4, taller.precioReparacion)
                        stmt.executeUpdate();
                    }
            }
        }
        println("CSV importado con exito")
    }
    fun listarTalleres(): List<Taller> {
        val lista = mutableListOf<Taller>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM taller").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Taller(
                                id_taller = rs.getInt("id_taller"),
                                nombre = rs.getString("nombre"),
                                ciudad = rs.getString("ciudad"),
                                propietario = rs.getString("propietario"),
                                precioReparacion = rs.getDouble("precio_reparacion")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun comprobarTallerExistente(idTaller: Int) {
        dataSource.connection.prepareStatement(
            "SELECT 1 FROM taller WHERE id_taller = ?"
        ).use { stmt ->
            stmt.setInt(1, idTaller)
            stmt.executeQuery().use { rs ->
                if (!rs.next()) {
                    throw IllegalArgumentException(
                        "El taller con id $idTaller no existe."
                    )
                }
            }
        }
    }

    fun consultarTallerPorId(id: Int): Taller? {
        var taller: Taller? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM taller WHERE id_taller = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        taller = Taller(
                            id_taller = rs.getInt("id_taller"),
                            nombre = rs.getString("nombre"),
                            ciudad = rs.getString("ciudad"),
                            propietario = rs.getString("propietario"),
                            precioReparacion = rs.getDouble("precio_reparacion")
                        )
                    }
                }
            }
        }
        return taller
    }

    fun insertarTaller(taller: Taller) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO taller(nombre, ciudad, propietario, precio_reparacion) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, taller.nombre)
                pstmt.setString(2, taller.ciudad)
                pstmt.setString(3, taller.propietario)
                pstmt.setDouble(4, taller.precioReparacion)
                pstmt.executeUpdate()
                println("Taller '${taller.nombre}' insertada con éxito.")
            }
        }
    }

    fun actualizarTaller(taller: Taller) {
        if (taller.id_taller == null) {
            println("No se puede actualizar una peiza sin id.")
            return
        }
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE taller SET nombre = ?, ciudad = ?, propietario = ?, precio_reparacion = ? WHERE id_taller = ?"
            ).use { pstmt ->
                pstmt.setString(1, taller.nombre)
                pstmt.setString(2, taller.ciudad)
                pstmt.setString(3, taller.propietario)
                pstmt.setDouble(4, taller.precioReparacion)
                pstmt.setInt(5, taller.id_taller)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Taller con id=${taller.id_taller} actualizada con éxito.")
                } else {
                    println("No se encontró ninguna taller con id=${taller.id_taller}.")
                }
            }
        }
    }

    fun eliminarTaller(id: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("DELETE FROM taller WHERE id_taller = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Taller con id=$id eliminada correctamente.")
                } else {
                    println("No se encontró ninguna taller con id=$id.")
                }
            }

            eliminarPiezaTallerPorTaller(conn, id);
        }
    }

    fun eliminarPiezaTallerPorTaller(conn: Connection, idTaller: Int) {
        var idTallerRS : Int? = null;

        conn.prepareStatement("SELECT id_taller FROM taller_pieza WHERE id_taller = ?").use { stmt ->
            stmt.setInt(1, idTaller)
            stmt.executeQuery().use { rs ->
                if (rs.next()) {
                    idTallerRS = rs.getInt(1)
                }
            }
        }

        if (idTallerRS != null) {
            conn.prepareStatement("DELETE FROM taller_pieza WHERE id_taller = ?").use { stmt ->
                stmt.setInt(1, idTaller)
                stmt.executeUpdate()
            }
        }
    }
}