package gestor

import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Piloto
import java.nio.file.Path
import java.sql.SQLException
import java.sql.Types

object GestorPilotoDAO {

    fun importarDeCSV(rutaCSV: Path) {
        val pilotos =  GestorCSV(rutaCSV).leerCSV<Piloto>()
        if (pilotos.isEmpty()) {
            println("No se encontraron pilotos válidos para importar.")
            return
        }

        val sql = """
            INSERT INTO piloto(id_piloto, nombre_piloto, escuderia, nacionalidad, puntos)
            VALUES (?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE 
                nombre_piloto = VALUES(nombre_piloto),
                escuderia = VALUES(escuderia),
                nacionalidad = VALUES(nacionalidad),
                puntos = VALUES(puntos)
        """.trimIndent()

        conectarBD()?.use { conn ->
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
        } ?: println("No se pudo establecer la conexión.")
    }

    //funcion que te devuelve todos los pilotos
    fun listarPilotos(): List<Piloto> {
        val lista = mutableListOf<Piloto>()
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM piloto").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Piloto(
                                id_piloto = rs.getInt("id_piloto"),
                                nombre = rs.getString("nombre_piloto"),
                                escuderia = rs.getString("escuderia"),
                                nacionalidad = rs.getString("nacionalidad"),
                                puntos = rs.getInt("puntos")
                            )
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return lista
    }

    //Funcion que te devuelve el piloto filtrado por id
    fun consultarPilotoPorId(id: Int): Piloto? {
        var piloto: Piloto? = null
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT * FROM piloto WHERE id_piloto = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        piloto = Piloto(
                            id_piloto = rs.getInt("id_piloto"),
                            nombre = rs.getString("nombre_piloto"),
                            escuderia = rs.getString("escuderia"),
                            nacionalidad = rs.getString("nacionalidad"),
                            puntos = rs.getInt("puntos")
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return piloto
    }

    //Funcion del insert que añade un nuevo piloto
    fun insertarPiloto(piloto: Piloto) {
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO piloto(nombre_piloto, escuderia, nacionalidad, puntos) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, piloto.nombre)
                pstmt.setString(2, piloto.escuderia)
                pstmt.setString(3, piloto.nacionalidad)
                pstmt.setInt(4, piloto.puntos)
                pstmt.executeUpdate()
                println("Piloto '${piloto.nombre}' insertado con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    //Funcion que actualiza un piloto existente
    fun actualizarPiloto(piloto: Piloto) {
        if (piloto.id_piloto == null) {
            println("No se puede actualizar un piloto sin id.")
            return
        }
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE piloto SET nombre_piloto = ?, escuderia = ?, nacionalidad = ?, puntos = ? WHERE id_piloto = ?"
            ).use { pstmt ->
                pstmt.setString(1, piloto.nombre)
                pstmt.setString(2, piloto.escuderia)
                pstmt.setString(3, piloto.nacionalidad)
                pstmt.setInt(4, piloto.puntos)
                pstmt.setInt(5, piloto.id_piloto)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Piloto con id=${piloto.id_piloto} actualizado con éxito.")
                } else {
                    println("No se encontró ningún piloto con id=${piloto.id_piloto}.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    //funcion que comprueba si el piloto tiene participaciones
    fun contarParticipacionesPiloto(idPiloto: Int): Int {
        var total = 0
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT COUNT(*) FROM participacion WHERE id_piloto = ?").use { pstmt ->
                pstmt.setInt(1, idPiloto)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        total = rs.getInt(1)
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return total
    }

    //funcion que elimina el piloto
    fun eliminarPiloto(id: Int) {
        conectarBD()?.use { conn ->
            conn.autoCommit = false
            try {
                //Borrar registros de la tabla de participaciones
                conn.prepareStatement("DELETE FROM participacion WHERE id_piloto = ?").use { pstmtPart ->
                    pstmtPart.setInt(1, id)
                    val participacionesBorradas = pstmtPart.executeUpdate()
                    if (participacionesBorradas > 0) {
                        println("Se han eliminado $participacionesBorradas participaciones")
                    }
                }

                //Borrar el registro de la tabla Piloto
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
        } ?: println("No se pudo establecer la conexión.")
    }

    //Consulta de la funcion que devuelve la media de puntos
    fun llamar_fn_calcular_media_puntos(): Double {
        var media = 0.0
        conectarBD()?.use { conn ->
            val sql = "{? = CALL fn_calcular_media_puntos()}"
            conn.prepareCall(sql).use { call ->
                call.registerOutParameter(1, Types.DECIMAL)
                call.execute()
                media = call.getDouble(1)
            }
        }
        return media
    }

    //Consulta de la funcion de los pilotos en la escuderia
    fun llamar_sp_consultar_pilotos_escuderia(escuderia: String) {
        conectarBD()?.use { conn ->
            val sql = "{CALL sp_consultar_pilotos_escuderia(?)}"
            conn.prepareCall(sql).use { call ->
                call.setString(1, escuderia)
                call.executeQuery().use { rs ->
                    var encontrado = false
                    while (rs.next()) {
                        encontrado = true
                        println(
                            "ID: ${rs.getInt("id_piloto")} | " +
                                    "Nombre: ${rs.getString("nombre_piloto")} | " +
                                    "Escudería: ${rs.getString("escuderia")} | " +
                                    "Nacionalidad: ${rs.getString("nacionalidad")} | " +
                                    "Puntos: ${rs.getInt("puntos")}"
                        )
                    }
                    if (!encontrado) {
                        println("No se encontraron pilotos para la escudería '$escuderia'.")
                    }
                }
            }
        }
    }

    //Modifica la información de los puntos con un update
    fun llamar_sp_cambiar_puntos_piloto(id: Int, nuevosPuntos: Int) {
        conectarBD()?.use { conn ->
            val sql = "{CALL sp_cambiar_puntos_piloto(?, ?)}"
            conn.prepareCall(sql).use { call ->
                call.setInt(1, id)
                call.setInt(2, nuevosPuntos)
                val filasAfectadas = call.executeUpdate()
                println("Procedimiento ejecutado. Filas actualizadas: $filasAfectadas")
            }
        }
    }
}