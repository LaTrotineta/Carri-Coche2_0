package com.github.La_Trotineta.Carri_Coche_2.dao.junfeng

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.junfeng.Coche
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.SQLException
import javax.sql.DataSource

/**
 * @author Junfeng Wangli
 * Entidad: Coche
 */
@Repository
class GestorCocheDAO(private val dataSource: DataSource) {

    fun importarDeCSV(rutaCSV: Path) {
        val coches = GestorCSV(rutaCSV).leerCSV<Coche>()
        if (coches.isEmpty()) {
            println("No se encontraron coches válidos para importar.")
            return
        }

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                for (coche in coches) {
                    conn.prepareStatement("INSERT INTO coche (matricula, modelo, marca, potencia, consumo, imagen) VALUES (?, ?, ?, ?, ?, ?)")
                        .use { pstmt ->
                            pstmt.setString(1, coche.matricula.uppercase())
                            pstmt.setString(2, coche.modelo.uppercase())
                            pstmt.setString(3, coche.marca.uppercase())
                            pstmt.setInt(4, coche.potencia)
                            pstmt.setDouble(5, coche.consumo)
                            pstmt.setBytes(5, coche.rutaImagen)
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

    fun listarCoches(): List<Coche> {
        val lista = mutableListOf<Coche>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM coche").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Coche(
                                matricula = rs.getString("matricula").uppercase(),
                                modelo = rs.getString("modelo"),
                                marca = rs.getString("marca"),
                                potencia = rs.getInt("potencia"),
                                consumo = rs.getDouble("consumo"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarCochePorMatricula(matricula: String): Coche? {
        var coche: Coche? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM coche WHERE matricula = ?").use { pstmt ->
                pstmt.setString(1, matricula.uppercase())
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        coche = Coche(
                            matricula = rs.getString("matricula").uppercase(),
                            modelo = rs.getString("modelo"),
                            marca = rs.getString("marca"),
                            potencia = rs.getInt("potencia"),
                            consumo = rs.getDouble("consumo"),
                            rutaImagen = rs.getBytes("imagen")
                        )
                    }
                }
            }
        }
        return coche
    }

    fun insertarCoche(coche: Coche) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("INSERT INTO coche (matricula, modelo, marca, potencia, consumo, imagen) VALUES (?, ?, ?, ?, ?, ?)")
                .use { pstmt ->
                    pstmt.setString(1, coche.matricula.uppercase())
                    pstmt.setString(2, coche.modelo.uppercase())
                    pstmt.setString(3, coche.marca.uppercase())
                    pstmt.setInt(4, coche.potencia)
                    pstmt.setDouble(5, coche.consumo)
                    pstmt.setBytes(6, coche.rutaImagen)
                    pstmt.executeUpdate()
                    println("Coche '${coche.matricula}' insertado con éxito.")
                }
        }
    }

    fun actualizarCoche(coche: Coche) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE coche SET modelo = ?, marca = ?, potencia = ?, consumo = ?, imagen = ? WHERE matricula = ?"
            ).use { pstmt ->
                pstmt.setString(1, coche.modelo)
                pstmt.setString(2, coche.marca)
                pstmt.setInt(3, coche.potencia)
                pstmt.setDouble(4, coche.consumo)
                pstmt.setBytes(5, coche.rutaImagen)
                pstmt.setString(6, coche.matricula)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Coche con id=${coche.matricula} actualizado con éxito.")
                } else {
                    println("No se encontró ningún coche con matricula=${coche.matricula}.")
                }
            }
        }
    }

    fun eliminarCoche(coche: Coche) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement("DELETE FROM coche WHERE matricula = ?").use { pstmt ->
                    pstmt.setString(1, coche.matricula)
                    val filas = pstmt.executeUpdate()
                    if (filas == 0) {
                        println("No se encontró ningún coche con matricula ${coche.matricula}.")
                    } else {
                        println("Coche eliminado con éxito.")
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar el coche (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun asociarEscuriaCoche(idEscuderia: Int, matricula: String, duracion: Int) {
        dataSource.connection.use { connection ->
            try {
                connection.autoCommit = false

                connection.prepareStatement("INSERT INTO coche_escuderia(id_escuderia, matricula, duracion) VALUES (?, ?, ?)")
                    .use { prepareStatement ->
                        prepareStatement.setInt(1, idEscuderia)
                        prepareStatement.setString(2, matricula)
                        prepareStatement.setInt(3, duracion)
                        prepareStatement.executeUpdate()
                    }

                connection.commit()
                println("Transferencia realizada con éxito.")
            } catch (e: SQLException) {
                try {
                    connection.rollback()
                    println("Transacción revertida debido a un error.")
                } catch (rollbackEx: SQLException) {
                    rollbackEx.printStackTrace()
                }
                if (e.message?.contains("UNIQUE constraint failed") == true) {
                    println("Intento de insertar clave duplicada.")
                } else {
                    throw e
                }
            }
        }
    }
}