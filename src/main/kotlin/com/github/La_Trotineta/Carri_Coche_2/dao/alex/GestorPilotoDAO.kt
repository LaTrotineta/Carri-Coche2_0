package com.github.La_Trotineta.Carri_Coche_2.dao.alex

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto
import org.springframework.stereotype.Repository
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types
import javax.sql.DataSource

@Repository
class GestorPilotoDAO(private val dataSource: DataSource) {

    fun importarDeCSV(rutaCSV: Path) {
        val pilotos = GestorCSV(rutaCSV).leerCSV<Piloto>()
        if (pilotos.isEmpty()) {
            println("No se encontraron pilotos válidos para importar.")
            return
        }

        // Sintaxis UPSERT compatible con SQLite y columna 'nombre'
        val sql = """
            INSERT INTO piloto(id_piloto, nombre, escuderia, nacionalidad, puntos)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(id_piloto) DO UPDATE SET
                nombre       = excluded.nombre,
                escuderia    = excluded.escuderia,
                nacionalidad = excluded.nacionalidad,
                puntos       = excluded.puntos
        """.trimIndent()

        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement(sql).use { pstmt ->
                    for (p in pilotos) {
                        if (p.id_piloto != null) {
                            pstmt.setInt(1, p.id_piloto)
                        } else {
                            pstmt.setNull(1, Types.INTEGER)
                        }
                        pstmt.setString(2, p.nombre)
                        pstmt.setString(3, p.escuderia)
                        pstmt.setString(4, p.nacionalidad)
                        pstmt.setInt(5, p.puntos)
                        pstmt.addBatch()
                    }
                    pstmt.executeBatch()
                }
                conn.commit()
                println("Se han importado ${pilotos.size} pilotos correctamente desde el CSV.")
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al importar pilotos a la BD (rollback realizado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun listarPilotos(): List<Piloto> {
        val lista = mutableListOf<Piloto>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM piloto").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Piloto(
                                id_piloto = rs.getInt("id_piloto"),
                                nombre = rs.getString("nombre"),
                                escuderia = rs.getString("escuderia"),
                                nacionalidad = rs.getString("nacionalidad"),
                                puntos = rs.getInt("puntos"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    fun consultarPilotoPorId(id: Int): Piloto? {
        var piloto: Piloto? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM piloto WHERE id_piloto = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        piloto = Piloto(
                            id_piloto = rs.getInt("id_piloto"),
                            nombre = rs.getString("nombre"),
                            escuderia = rs.getString("escuderia"),
                            nacionalidad = rs.getString("nacionalidad"),
                            puntos = rs.getInt("puntos"),
                            rutaImagen = rs.getBytes("imagen")
                        )
                    }
                }
            }
        }
        return piloto
    }

    fun insertarPiloto(piloto: Piloto) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO piloto(nombre, escuderia, nacionalidad, puntos, imagen) VALUES (?, ?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, piloto.nombre)
                pstmt.setString(2, piloto.escuderia)
                pstmt.setString(3, piloto.nacionalidad)
                pstmt.setInt(4, piloto.puntos)
                if (piloto.rutaImagen != null) {
                    pstmt.setBytes(5, piloto.rutaImagen)
                } else {
                    pstmt.setNull(5, Types.BLOB)
                }
                pstmt.executeUpdate()
                println("Piloto '${piloto.nombre}' insertado con éxito.")
            }
        }
    }

    fun actualizarPiloto(piloto: Piloto) {
        if (piloto.id_piloto == null) {
            println("No se puede actualizar un piloto sin id.")
            return
        }
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE piloto SET nombre = ?, escuderia = ?, nacionalidad = ?, puntos = ?, imagen = ? WHERE id_piloto = ?"
            ).use { pstmt ->
                pstmt.setString(1, piloto.nombre)
                pstmt.setString(2, piloto.escuderia)
                pstmt.setString(3, piloto.nacionalidad)
                pstmt.setInt(4, piloto.puntos)
                if (piloto.rutaImagen != null) {
                    pstmt.setBytes(5, piloto.rutaImagen)
                } else {
                    pstmt.setNull(5, Types.BLOB)
                }
                pstmt.setInt(6, piloto.id_piloto)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Piloto con id=${piloto.id_piloto} actualizado con éxito.")
                } else {
                    println("No se encontró ningún piloto con id=${piloto.id_piloto}.")
                }
            }
        }
    }

    fun contarParticipacionesPiloto(idPiloto: Int): Int {
        var total = 0
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT COUNT(*) FROM participacion WHERE id_piloto = ?").use { pstmt ->
                pstmt.setInt(1, idPiloto)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        total = rs.getInt(1)
                    }
                }
            }
        }
        return total
    }

    fun eliminarPiloto(id: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                conn.prepareStatement("DELETE FROM participacion WHERE id_piloto = ?").use { pstmtPart ->
                    pstmtPart.setInt(1, id)
                    val participacionesBorradas = pstmtPart.executeUpdate()
                    if (participacionesBorradas > 0) {
                        println("Se han eliminado $participacionesBorradas participaciones")
                    }
                }

                conn.prepareStatement("DELETE FROM piloto WHERE id_piloto = ?").use { pstmtPiloto ->
                    pstmtPiloto.setInt(1, id)
                    val filas = pstmtPiloto.executeUpdate()
                    if (filas == 0) {
                        println("No se encontró ningún piloto con id=$id.")
                    } else {
                        println("Piloto eliminado con éxito.")
                    }
                }
                conn.commit()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error al eliminar el piloto (rollback ejecutado): ${e.message}")
            } finally {
                conn.autoCommit = true
            }
        }
    }

    // Reemplazo SQL estándar para SQLite (en lugar de función almacenada de MySQL)
    fun calcularMediaPuntos(): Double {
        var media = 0.0
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT COALESCE(AVG(puntos), 0.0) FROM piloto").use { rs ->
                    if (rs.next()) {
                        media = rs.getDouble(1)
                    }
                }
            }
        }
        return media
    }

    // Reemplazo SQL estándar para SQLite (en lugar de procedimiento almacenado)
    fun consultarPilotosEscuderia(escuderia: String): List<Piloto> {
        val lista = mutableListOf<Piloto>()
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM piloto WHERE escuderia = ?").use { pstmt ->
                pstmt.setString(1, escuderia)
                pstmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Piloto(
                                id_piloto = rs.getInt("id_piloto"),
                                nombre = rs.getString("nombre"),
                                escuderia = rs.getString("escuderia"),
                                nacionalidad = rs.getString("nacionalidad"),
                                puntos = rs.getInt("puntos"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        return lista
    }

    // Reemplazo SQL estándar para SQLite
    fun cambiarPuntosPiloto(id: Int, nuevosPuntos: Int) {
        dataSource.connection.use { conn ->
            conn.prepareStatement("UPDATE piloto SET puntos = ? WHERE id_piloto = ?").use { pstmt ->
                pstmt.setInt(1, nuevosPuntos)
                pstmt.setInt(2, id)
                val filasAfectadas = pstmt.executeUpdate()
                println("Puntos actualizados. Filas afectadas: $filasAfectadas")
            }
        }
    }
}