package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Escuderia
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
        val escuderias = GestorCSV(rutaCSV).leerCSV<Escuderia>()
        if (escuderias.isEmpty()) {
            println("No se encontraron circuitos válidos para importar.")
            return
        }

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(
                    """
            INSERT INTO escuderia (id_escuderia, nombre, pais, anio_fundacion, presupuesto)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(id_escuderia) DO UPDATE SET
                nombre         = excluded.nombre,
                pais           = excluded.pais,
                anio_fundacion = excluded.anio_fundacion,
                presupuesto    = excluded.presupuesto
            """.trimIndent()
                ).use { pstmt ->
                    for (escuderia in escuderias) {
                        if (escuderia.idEscuderia != null) {
                            pstmt.setInt(1, escuderia.idEscuderia)
                        } else {
                            pstmt.setNull(1, Types.INTEGER)
                        }
                        pstmt.setString(2, escuderia.nombre)
                        pstmt.setString(3, escuderia.pais)
                        pstmt.setInt(4, escuderia.anioFundacion)
                        pstmt.setDouble(5, escuderia.presupuesto)
                        pstmt.addBatch()
                    }
                    pstmt.executeBatch()
                }
                conn.commit()
                println("Se han importado ${escuderias.size} escuderias correctamente desde el CSV.")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al importar escuderias a la BD (rollback realizado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun listarEscuderias(): List<Escuderia> {
        val lista = mutableListOf<Escuderia>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM escuderia").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Escuderia(
                                idEscuderia = rs.getInt("id_escuderia"),
                                nombre = rs.getString("nombre"),
                                pais = rs.getString("pais"),
                                anioFundacion = rs.getInt("anio_fundacion"),
                                presupuesto = rs.getDouble("presupuesto")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarEscuderiaPorId(id: Int): Escuderia? {
        var escuderia: Escuderia? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM escuderia WHERE id_escuderia = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        escuderia = Escuderia(
                            idEscuderia = rs.getInt("id_escuderia"),
                            nombre = rs.getString("nombre"),
                            pais = rs.getString("pais"),
                            anioFundacion = rs.getInt("anio_fundacion"),
                            presupuesto = rs.getDouble("presupuesto")
                        )
                    }
                }
            }
        }
        return escuderia
    }

    fun insertarEscuderia(escuderia: Escuderia) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("INSERT INTO escuderia(id_escuderia, nombre, pais, anio_fundacion, presupuesto) VALUES (?, ?, ?, ?, ?)")
                .use { pstmt ->
                    pstmt.setInt(1, escuderia.idEscuderia as Int)
                    pstmt.setString(2, escuderia.nombre.uppercase())
                    pstmt.setString(3, escuderia.pais.uppercase())
                    pstmt.setInt(4, escuderia.anioFundacion)
                    pstmt.setDouble(5, escuderia.presupuesto)
                    pstmt.executeUpdate()
                    println("Escuderia '${escuderia.idEscuderia}' insertado con éxito.")
                }
        }
    }

    fun actualizarEscuderia(escuderia: Escuderia) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE escuderia SET nombre = ?, pais = ?, anio_fundacion = ?, presupuesto = ? WHERE id_escuderia = ?"
            ).use { pstmt ->
                pstmt.setString(1, escuderia.nombre)
                pstmt.setString(2, escuderia.pais)
                pstmt.setInt(3, escuderia.anioFundacion)
                pstmt.setDouble(4, escuderia.presupuesto)
                pstmt.setInt(5, escuderia.idEscuderia as Int)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Escuderia con id=${escuderia.idEscuderia} actualizado con éxito.")
                } else {
                    println("No se encontró ningún escuderia con id ${escuderia.idEscuderia}.")
                }
            }
        }
    }

    fun eliminarEscuderia(escuderia: Escuderia) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement("DELETE FROM escuderia WHERE id_escuderia = ?").use { pstmt ->
                    pstmt.setInt(1, escuderia.idEscuderia as Int)
                    val filas = pstmt.executeUpdate()
                    if (filas == 0) {
                        println("No se encontró ningún escuderia con id ${escuderia.idEscuderia}.")
                    } else {
                        println("Escuderia eliminado con éxito.")
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar el escuderia (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }
}