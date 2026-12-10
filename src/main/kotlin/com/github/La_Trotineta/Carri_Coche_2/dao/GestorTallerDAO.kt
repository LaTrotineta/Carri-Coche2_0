package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Taller
import java.nio.file.Path
import java.sql.Connection
import kotlin.use

object GestorTallerDAO {
    fun importarCSV() {
        val lista = GestorCSV(Path.of("datos/talleres.csv")).leerCSV<Taller>();
        conectarBD()?.use { conn ->
            lista.forEach { taller ->
                conn.prepareStatement("INSERT INTO talleres (nombre, ciudad, propietario, precio_reparacion) VALUES (?,?,?,?)")
                    .use { stmt ->
                        stmt.setString(1, taller.nombre)
                        stmt.setString(2, taller.ciudad)
                        stmt.setString(3, taller.propietario)
                        stmt.setDouble(4, taller.precioReparacion)
                        stmt.executeUpdate();
                    }
            }
        }?: println("No se pudo establecer la conexión.")
        println("CSV importado con exito")
    }
    fun listarTalleres(): List<Taller> {
        val lista = mutableListOf<Taller>()
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM talleres").use { rs ->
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
        } ?: println("No se pudo establecer la conexión.")
        return lista
    }

    fun consultarTallerPorId(id: Int): Taller? {
        var taller: Taller? = null
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT * FROM talleres WHERE id_taller = ?").use { pstmt ->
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
        } ?: println("No se pudo establecer la conexión.")
        return taller
    }

    fun insertarTaller(taller: Taller) {
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO talleres(nombre, ciudad, propietario, precio_reparacion) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, taller.nombre)
                pstmt.setString(2, taller.ciudad)
                pstmt.setString(3, taller.propietario)
                pstmt.setDouble(4, taller.precioReparacion)
                pstmt.executeUpdate()
                println("Taller '${taller.nombre}' insertada con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun actualizarTaller(taller: Taller) {
        if (taller.id_taller == null) {
            println("No se puede actualizar una peiza sin id.")
            return
        }
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE talleres SET nombre = ?, ciudad = ?, propietario = ?, precio_reparacion = ? WHERE id_taller = ?"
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
        } ?: println("No se pudo establecer la conexión.")
    }

    fun eliminarTaller(id: Int) {
        conectarBD()?.use { conn ->
            conn.prepareStatement("DELETE FROM talleres WHERE id_taller = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Taller con id=$id eliminada correctamente.")
                } else {
                    println("No se encontró ninguna taller con id=$id.")
                }
            }

            eliminarPiezaTallerPorTaller(conn, id);
        } ?: println("No se pudo establecer la conexión.")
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