package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.model.Coche
import com.github.La_Trotineta.Carri_Coche_2.model.Mecanico
import org.springframework.stereotype.Repository
import javax.sql.DataSource

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

@Repository
class MecanicoDAO(private val dataSource: DataSource) {
    fun listarMecanicos(): List<Mecanico> {
        val lista = mutableListOf<Mecanico>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM mecanico").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Mecanico(
                                id_mecanico = rs.getInt("id_mecanico"),
                                nombre = rs.getString("nombre"),
                                especialidad = rs.getString("especialidad"),
                                experiencia = rs.getInt("experiencia"),
                                tarifaHora = rs.getDouble("tarifa_hora"),
                                rutaImagen = rs.getBytes("imagen")
                            )
                        )
                    }
                }
            }
        }
        for (mecanicos in lista) {
            println(
                "ID: ${mecanicos.id_mecanico}, " +
                        "Nombre: ${mecanicos.nombre}, " +
                        "Especialidad: ${mecanicos.especialidad}, " +
                        "Experiencia: ${mecanicos.experiencia}, " +
                        "Tarifa: ${mecanicos.tarifaHora} "
            )
        }
        return lista
    }

    fun insertarMecanico(mecanico: Mecanico) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO mecanico(nombre, especialidad, experiencia, tarifa_hora) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, mecanico.nombre)
                pstmt.setString(2, mecanico.especialidad)
                pstmt.setInt(3, mecanico.experiencia)
                pstmt.setDouble(4, mecanico.tarifaHora)
                pstmt.executeUpdate()
                println("Mecanico '${mecanico.nombre}' insertado con éxito.")
            }
        }
    }

    fun actualizarMecanico(mecanico: Mecanico) {
        if (mecanico.id_mecanico == null) {
            println("No se puede actualizar un mecanico sin id.")
            return
        }
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE mecanico SET nombre = ?, especialidad = ?, experiencia = ?, tarifa_hora = ? WHERE id_mecanico = ?"
            ).use { pstmt ->
                pstmt.setString(1, mecanico.nombre)
                pstmt.setString(2, mecanico.especialidad)
                pstmt.setInt(3, mecanico.experiencia)
                pstmt.setDouble(4, mecanico.tarifaHora)
                pstmt.setInt(5, mecanico.id_mecanico)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Mecanico con id=${mecanico.id_mecanico} actualizado con éxito.")
                } else {
                    println("No se encontró ningun mecanico con id=${mecanico.id_mecanico}.")
                }
            }
        }
    }

    fun eliminarMecanico(idMecanico: Int) {
        dataSource.connection.use { conn ->
            conn.autoCommit = false
            try {
                val reparaciones = conn.prepareStatement("DELETE FROM reparar WHERE id_mecanico = ?").use {
                    it.setInt(1, idMecanico)
                    it.executeUpdate()
                }
                val filas = conn.prepareStatement("DELETE FROM mecanico WHERE id_mecanico = ?").use {
                    it.setInt(1, idMecanico)
                    it.executeUpdate()
                }
                conn.commit()

                if (filas > 0) {
                    println("Mecanico con id=$idMecanico eliminado correctamente.")
                    if (reparaciones > 0) {
                        println("También se borraron $reparaciones registros de la tabla 'reparar'.")
                    }
                } else {
                    println("No se encontró ningun mecanico con id=$idMecanico.")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }

    fun consultarMecanicoPorId(id: Int): Mecanico? {
        var mecanico: Mecanico? = null
        dataSource.connection.use { conn ->
            conn.prepareStatement("SELECT * FROM mecanico WHERE id_mecanico = ?").use { pstmt ->
                pstmt.setInt(1, id)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        mecanico = Mecanico(
                            id_mecanico = rs.getInt("id_mecanico"),
                            nombre = rs.getString("nombre"),
                            especialidad = rs.getString("especialidad"),
                            experiencia = rs.getInt("experiencia"),
                            tarifaHora = rs.getDouble("tarifaHora"),
                            rutaImagen = rs.getBytes("rutaImagen")
                        )
                    }
                }
            }
        }
        return mecanico
    }
}