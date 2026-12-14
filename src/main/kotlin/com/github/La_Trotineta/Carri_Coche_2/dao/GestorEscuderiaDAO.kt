package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Circuito
import com.github.La_Trotineta.Carri_Coche_2.model.Coche
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types
import javax.sql.DataSource

/**
 * @author Junfeng Wangli
 * Entidad: Escuderia
 */
@Repository
class GestorEscuderiaDAO(private val dataSource: DataSource) {

    fun importarDeCSV(rutaCSV: Path) {
        val coches = GestorCSV(rutaCSV).leerCSV<Coche>()
        if (coches.isEmpty()) {
            println("No se encontraron circuitos válidos para importar.")
            return
        }

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                for (coche in coches) {
                    conn.prepareStatement("INSERT INTO coches(matricula, modelo, marca, potencia, consumo) VALUES (?, ?, ?, ?, ?)").use { pstmt ->
                        pstmt.setString(1, coche.matricula.uppercase())
                        pstmt.setString(2, coche.modelo.uppercase())
                        pstmt.setString(3, coche.marca.uppercase())
                        pstmt.setInt(4, coche.potencia)
                        pstmt.setDouble(5, coche.consumo)
                        pstmt.executeUpdate()
                    }
                }
                conn.commit()
                println("Se han importado ${coches.size} coches correctamente desde el CSV.")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al importar coches a la BD (rollback realizado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun listarCircuitos(): List<Circuito> {
        val lista = mutableListOf<Circuito>()
        dataSource.connection.use { conn ->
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
        }
        return lista
    }

    //Funcion que te devuelve el circuito filtrado por id
    fun consultarCircuitoPorId(id: Int): Circuito? {
        var circuito: Circuito? = null
        dataSource.connection.use { conn ->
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
        }
        return circuito
    }

    //Funcion del insert que añade un nuevo circuito
    fun insertarCircuito(circuito: Circuito) {
        dataSource.connection.use { conn ->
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
        }
    }

    //Funcion que actualiza un circuito existente
    fun actualizarCircuito(circuito: Circuito) {
        if (circuito.id_circuito == null) {
            println("No se puede actualizar un circuito sin id.")
            return
        }
        dataSource.connection.use { conn ->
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
        }
    }

    //funcion que comprueba si el circuito tiene participaciones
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

    //funcion que elimina el circuito
    fun eliminarCircuito(id: Int) {
        dataSource.connection.use { conn ->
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
        }
    }
}