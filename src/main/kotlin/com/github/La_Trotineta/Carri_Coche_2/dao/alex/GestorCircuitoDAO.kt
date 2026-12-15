package com.github.La_Trotineta.Carri_Coche_2.dao.alex

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Circuito
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types
import javax.sql.DataSource

/**
 * @author Alexander Juan Drago
 * Entidad: Circuitos, Piloto
 */
@Repository
class GestorCircuitoDAO(private val dataSource: DataSource) {

    fun importarDeCSV(rutaCSV: Path) {
        val circuitos = GestorCSV(rutaCSV).leerCSV<Circuito>()
        if (circuitos.isEmpty()) {
            println("No se encontraron circuitos válidos para importar.")
            return
        }

        val sql = """
            INSERT INTO circuito (id_circuito, nombre, pais, curvas, longitud)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(id_circuito) DO UPDATE SET
                nombre   = excluded.nombre,
                pais     = excluded.pais,
                curvas   = excluded.curvas,
                longitud = excluded.longitud
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    for (c in circuitos) {
                        pstmt.setInt(1, c.id_circuito)
                        pstmt.setString(2, c.nombre)
                        pstmt.setString(3, c.pais)
                        pstmt.setInt(4, c.curvas)
                        pstmt.setDouble(5, c.longitud)
                        pstmt.addBatch()
                    }
                    pstmt.executeBatch()
                }
                conn.commit()
                println("Se han importado ${circuitos.size} circuitos correctamente desde el CSV.")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al importar circuitos a la BD (rollback realizado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    // Función que devuelve todos los circuitos
    fun listarCircuitos(): List<Circuito> {
        val lista = mutableListOf<Circuito>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM circuito").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Circuito(
                                id_circuito = rs.getInt("id_circuito"),
                                nombre = rs.getString("nombre"),
                                pais = rs.getString("pais"),
                                curvas = rs.getInt("curvas"),
                                longitud = rs.getDouble("longitud"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    // Función que devuelve el circuito filtrado por id
    fun consultarCircuitoPorId(id: Int): Circuito? {
        var circuito: Circuito? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM circuito WHERE id_circuito = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        circuito = Circuito(
                            id_circuito = rs.getInt("id_circuito"),
                            nombre = rs.getString("nombre"),
                            pais = rs.getString("pais"),
                            curvas = rs.getInt("curvas"),
                            longitud = rs.getDouble("longitud"),
                            rutaImagen = rs.getBytes("imagen")
                        )
                    }
                }
            }
        }
        return circuito
    }

    // Función del insert que añade un nuevo circuito
    fun insertarCircuito(circuito: Circuito) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO circuito(nombre, pais, curvas, longitud, imagen) VALUES (?, ?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, circuito.nombre)
                pstmt.setString(2, circuito.pais)
                pstmt.setInt(3, circuito.curvas)
                pstmt.setDouble(4, circuito.longitud)
                if (circuito.rutaImagen != null) {
                    pstmt.setBytes(5, circuito.rutaImagen)
                } else {
                    pstmt.setNull(5, Types.BLOB)
                }
                pstmt.executeUpdate()
                println("Circuito '${circuito.nombre}' insertado con éxito.")
            }
        }
    }

    // Función que actualiza un circuito existente
    fun actualizarCircuito(circuito: Circuito) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE circuito SET nombre = ?, pais = ?, curvas = ?, longitud = ?, imagen = ? WHERE id_circuito = ?"
            ).use { pstmt ->
                pstmt.setString(1, circuito.nombre)
                pstmt.setString(2, circuito.pais)
                pstmt.setInt(3, circuito.curvas)
                pstmt.setDouble(4, circuito.longitud)
                if (circuito.rutaImagen != null) {
                    pstmt.setBytes(5, circuito.rutaImagen)
                } else {
                    pstmt.setNull(5, Types.BLOB)
                }
                pstmt.setInt(6, circuito.id_circuito)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Circuito con id=${circuito.id_circuito} actualizado con éxito.")
                } else {
                    println("No se encontró ningún circuito con id=${circuito.id_circuito}.")
                }
            }
        }
    }

    // Función que comprueba si el circuito tiene participaciones
    fun contarParticipacionesCircuito(idCircuito: Int): Int {
        var total = 0
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT COUNT(*) FROM participacion WHERE id_circuito = ?").use { pstmt ->
                pstmt.setInt(1, idCircuito)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        total = rs.getInt(1)
                    }
                }
            }
        }
        return total
    }

    // Función que elimina el circuito
    fun eliminarCircuito(id: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                // Borrar registros de la tabla de participaciones
                conn.prepareStatement("DELETE FROM participacion WHERE id_circuito = ?").use { pstmtPart ->
                    pstmtPart.setInt(1, id)
                    val participacionesBorradas = pstmtPart.executeUpdate()
                    if (participacionesBorradas > 0) {
                        println("Se han eliminado $participacionesBorradas participaciones")
                    }
                }

                // Borrar el registro de la tabla circuito
                conn.prepareStatement("DELETE FROM circuito WHERE id_circuito = ?").use { pstmtCirc ->
                    pstmtCirc.setInt(1, id)
                    val filas = pstmtCirc.executeUpdate()
                    if (filas == 0) {
                        println("No se encontró ningún circuito con id=$id.")
                    } else {
                        println("Circuito eliminado con éxito.")
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar el circuito (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }
}