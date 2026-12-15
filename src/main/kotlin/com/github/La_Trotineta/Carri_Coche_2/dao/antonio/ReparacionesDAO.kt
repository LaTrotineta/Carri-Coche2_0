package com.github.La_Trotineta.Carri_Coche_2.dao.antonio

import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Reparacion
import org.springframework.stereotype.Repository
import java.nio.file.Path
import javax.sql.DataSource

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */


@Repository
class ReparacionesDAO(private val dataSource: DataSource) {

    fun importarReparacionesCSVaBD() {
        val listaReparaciones = GestorCSV(Path.of("datos/reparaciones.csv")).leerCSV<Reparacion>()

        if (listaReparaciones.isEmpty()) {
            println("No hay datos válidos en el CSV para importar.")
            return
        }

        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeUpdate("DELETE FROM reparar")
                stmt.executeUpdate("DELETE FROM reparaciones")
                stmt.executeUpdate("ALTER TABLE reparaciones AUTO_INCREMENT = 1")
            }

            val sqlInsert =
                "INSERT INTO reparaciones (matricula, descripcion, fecha_entrada, estado, coste_total) VALUES (?, ?, ?, ?, ?)"

            conn.prepareStatement(sqlInsert).use { pstmt ->
                var importados = 0

                for (reparacion in listaReparaciones) {
                    try {
                        pstmt.setString(1, reparacion.matricula)
                        pstmt.setString(2, reparacion.descripcion)
                        pstmt.setString(3, reparacion.fecha_entrada)
                        pstmt.setString(4, reparacion.estado)
                        pstmt.setDouble(5, reparacion.coste_total)

                        pstmt.executeUpdate()
                        importados++
                    } catch (e: Exception) {
                        println("Error al importar la reparación '${reparacion.matricula}': ${e.message}")
                    }
                }
                println("Importación finalizada: $importados de ${listaReparaciones.size} reparaciones añadidas a la BD.")
            }
        }
    }

    fun listarReparaciones(): List<Reparacion> {
        val lista = mutableListOf<Reparacion>()
        dataSource.connection.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM reparaciones").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Reparacion(
                                id_reparacion = rs.getInt("id_reparacion"),
                                matricula = rs.getString("matricula"),
                                descripcion = rs.getString("descripcion"),
                                fecha_entrada = rs.getString("fecha_entrada"),
                                estado = rs.getString("estado"),
                                coste_total = rs.getDouble("coste_total")
                            )
                        )
                    }
                }
            }
        }

        for (rep in lista) {
            println(
                "ID: ${rep.id_reparacion}, " +
                        "Matrícula: ${rep.matricula}, " +
                        "Descripción: ${rep.descripcion}, " +
                        "Fecha: ${rep.fecha_entrada}, " +
                        "Estado: ${rep.estado}, " +
                        "Coste Total: ${rep.coste_total}€"
            )
        }
        return lista
    }

    fun insertarReparacion(reparacion: Reparacion) {
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "INSERT INTO reparaciones(matricula, descripcion, fecha_entrada, estado, coste_total) VALUES (?, ?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, reparacion.matricula)
                pstmt.setString(2, reparacion.descripcion)
                pstmt.setString(3, reparacion.fecha_entrada)
                pstmt.setString(4, reparacion.estado)
                pstmt.setDouble(5, reparacion.coste_total)
                pstmt.executeUpdate()
                println("Reparación para matrícula '${reparacion.matricula}' insertada con éxito.")
            }
        }
    }

    fun actualizarReparacion(reparacion: Reparacion) {
        if (reparacion.id_reparacion == null) {
            println("No se puede actualizar una reparación sin id.")
            return
        }
        dataSource.connection.use { conn ->
            conn.prepareStatement(
                "UPDATE reparaciones SET matricula = ?, descripcion = ?, fecha_entrada = ?, estado = ?, coste_total = ? WHERE id_reparacion = ?"
            ).use { pstmt ->
                pstmt.setString(1, reparacion.matricula)
                pstmt.setString(2, reparacion.descripcion)
                pstmt.setString(3, reparacion.fecha_entrada)
                pstmt.setString(4, reparacion.estado)
                pstmt.setDouble(5, reparacion.coste_total)
                pstmt.setInt(6, reparacion.id_reparacion)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Reparación con id=${reparacion.id_reparacion} actualizada con éxito.")
                } else {
                    println("No se encontró ninguna reparación con id=${reparacion.id_reparacion}.")
                }
            }
        }
    }

    fun eliminarReparacion(idReparacion: Int) {
        dataSource.connection.use { conn ->
            // Transacción: o se borra todo o no se borra nada
            conn.autoCommit = false
            try {
                val relaciones = conn.prepareStatement("DELETE FROM reparar WHERE id_reparacion = ?").use {
                    it.setInt(1, idReparacion)
                    it.executeUpdate()
                }
                val filas = conn.prepareStatement("DELETE FROM reparaciones WHERE id_reparacion = ?").use {
                    it.setInt(1, idReparacion)
                    it.executeUpdate()
                }
                conn.commit()

                if (filas > 0) {
                    println("Reparación con id=$idReparacion eliminada correctamente.")
                    if (relaciones > 0) {
                        println("También se borraron $relaciones registros de la tabla 'reparar'.")
                    }
                } else {
                    println("No se encontró ninguna reparación con id=$idReparacion.")
                }
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = true
            }
        }
    }
}