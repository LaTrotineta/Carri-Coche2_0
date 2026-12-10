package gestor

import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Circuito
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types
/*
@author Alexander Juan
Entidad: Circuito, Piloto y Participacion
*/
object GestorCircuitoDAO {

    fun importarDeCSV(rutaCSV: Path) {
        val circuitos = GestorCSV(rutaCSV).leerCSV<Circuito>()
        if (circuitos.isEmpty()) {
            println("No se encontraron circuitos válidos para importar.")
            return
        }

        val sql = """
            INSERT INTO circuitos(id_circuito, nombre_circuito, pais, curvas, longitud)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE 
                nombre_circuito = VALUES(nombre_circuito),
                pais = VALUES(pais),
                curvas = VALUES(curvas),
                longitud = VALUES(longitud)
        """.trimIndent()

        conectarBD()?.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    for (c in circuitos) {
                        if (c.id_circuito != null) {
                            pstmt.setInt(1, c.id_circuito)
                        } else {
                            pstmt.setNull(1, Types.INTEGER)
                        }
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
        } ?: println("No se pudo establecer la conexión.")
    }

    //funcion que te devuelve todos los circuitos
    fun listarCircuitos(): List<Circuito> {
        val lista = mutableListOf<Circuito>()
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM circuitos").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Circuito(
                                id_circuito = rs.getInt("id_circuito"),
                                nombre = rs.getString("nombre_circuito"),
                                pais = rs.getString("pais"),
                                curvas = rs.getInt("curvas"),
                                longitud = rs.getDouble("longitud")
                            )
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return lista
    }

    //Funcion que te devuelve el circuito filtrado por id
    fun consultarCircuitoPorId(id: Int): Circuito? {
        var circuito: Circuito? = null
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT * FROM circuitos WHERE id_circuito = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        circuito = Circuito(
                            id_circuito = rs.getInt("id_circuito"),
                            nombre = rs.getString("nombre_circuito"),
                            pais = rs.getString("pais"),
                            curvas = rs.getInt("curvas"),
                            longitud = rs.getDouble("longitud")
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return circuito
    }

    //Funcion del insert que añade un nuevo circuito
    fun insertarCircuito(circuito: Circuito) {
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO circuitos(nombre_circuito, pais, curvas, longitud) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, circuito.nombre)
                pstmt.setString(2, circuito.pais)
                pstmt.setInt(3, circuito.curvas)
                pstmt.setDouble(4, circuito.longitud)
                pstmt.executeUpdate()
                println("Circuito '${circuito.nombre}' insertado con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    //Funcion que actualiza un circuito existente
    fun actualizarCircuito(circuito: Circuito) {
        if (circuito.id_circuito == null) {
            println("No se puede actualizar un circuito sin id.")
            return
        }
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE circuitos SET nombre_circuito = ?, pais = ?, curvas = ?, longitud = ? WHERE id_circuito = ?"
            ).use { pstmt ->
                pstmt.setString(1, circuito.nombre)
                pstmt.setString(2, circuito.pais)
                pstmt.setInt(3, circuito.curvas)
                pstmt.setDouble(4, circuito.longitud)
                pstmt.setInt(5, circuito.id_circuito)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Circuito con id=${circuito.id_circuito} actualizado con éxito.")
                } else {
                    println("No se encontró ningún circuito con id=${circuito.id_circuito}.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    //funcion que comprueba si el circuito tiene participaciones
    fun contarParticipacionesCircuito(idCircuito: Int): Int {
        var total = 0
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT COUNT(*) FROM participacion WHERE id_circuito = ?").use { pstmt ->
                pstmt.setInt(1, idCircuito)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        total = rs.getInt(1)
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return total
    }

    //funcion que elimina el circuito
    fun eliminarCircuito(id: Int) {
        conectarBD()?.use { conn ->
            conn.autoCommit = false
            try {
                //Borrar registros de la tabla de participaciones
                conn.prepareStatement("DELETE FROM participacion WHERE id_circuito = ?").use { pstmtPart ->
                    pstmtPart.setInt(1, id)
                    val participacionesBorradas = pstmtPart.executeUpdate()
                    if (participacionesBorradas > 0) {
                        println("Se han eliminado $participacionesBorradas participaciones")
                    }
                }

                //Borrar el registro de la tabla Circuitos
                conn.prepareStatement("DELETE FROM circuitos WHERE id_circuito = ?").use { pstmtCirc ->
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
        } ?: println("No se pudo establecer la conexión.")
    }
}