package com.github.La_Trotineta.Carri_Coche_2.dao
import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.gestor.GestorCSV
import com.github.La_Trotineta.Carri_Coche_2.model.Reparacion
import java.nio.file.Path
import kotlin.io.use

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */


object ReparacionesDAO {

    fun importarReparacionesCSVaBD() {
        val listaReparaciones = GestorCSV(Path.of("datos/reparaciones.csv")).leerCSV<Reparacion>()

        if (listaReparaciones.isEmpty()) {
            println("No hay datos válidos en el CSV para importar.")
            return
        }

        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeUpdate("DELETE FROM reparar")
                stmt.executeUpdate("DELETE FROM reparaciones")
                stmt.executeUpdate("ALTER TABLE reparaciones AUTO_INCREMENT = 1")
            }

            val sqlInsert = "INSERT INTO reparaciones (matricula, descripcion, fecha_entrada, estado, coste_total) VALUES (?, ?, ?, ?, ?)"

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
        } ?: println("Error: No se pudo conectar a la base de datos.")
    }

    fun listarReparaciones(): List<Reparacion> {
        val lista = mutableListOf<Reparacion>()
        conectarBD()?.use { conn ->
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
        } ?: println("No se pudo establecer la conexión.")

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
        conectarBD()?.use { conn ->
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
        } ?: println("No se pudo establecer la conexión.")
    }

    fun actualizarReparacion(reparacion: Reparacion) {
        if (reparacion.id_reparacion == null) {
            println("No se puede actualizar una reparación sin id.")
            return
        }
        conectarBD()?.use { conn ->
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
        } ?: println("No se pudo establecer la conexión.")
    }

    fun modificarReparacion() {
        var idReparacion = 0
        var idValido = false

        do {
            println("Introduce el ID de la reparación a modificar:")
            val bandera = readln().toIntOrNull()
            if (bandera == null) {
                println("Error, ID no válido.")
            } else {
                idReparacion = bandera
                idValido = true
            }
        } while (!idValido)

        var costeActual = 0.0
        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT matricula, coste_total FROM reparaciones WHERE id_reparacion = ?")
                .use { stmt ->
                    stmt.setInt(1, idReparacion)
                    stmt.executeQuery().use { rs ->
                        if (!rs.next()) {
                            println("No se encontró la reparación.")
                            return
                        }
                        println("Reparación encontrada -> Matrícula: ${rs.getString("matricula")}")
                        costeActual = Math.round(rs.getDouble("coste_total") * 100) / 100.0
                    }
                }
        } ?: return

        println("Nueva matrícula: ")
        val matricula = readln()

        println("Nueva descripción: ")
        val descripcion = readln()

        println("Nueva fecha de entrada (YYYY-MM-DD): ")
        val fecha = readln()

        println("Nuevo estado (PENDIENTE / EN PROCESO / FINALIZADA): ")
        val estado = readln().uppercase()

        val reparacionModificada = Reparacion(idReparacion, matricula, descripcion, fecha, estado, costeActual)
        actualizarReparacion(reparacionModificada)
    }

    fun eliminarReparacion() {
        var idReparacion: Int?
        do {
            println("Introduce el ID de la reparación a eliminar:")
            idReparacion = readln().toIntOrNull()
        } while (idReparacion == null)

        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT matricula, descripcion FROM reparaciones WHERE id_reparacion = ?").use { stmt ->
                stmt.setInt(1, idReparacion)
                stmt.executeQuery().use { rs ->
                    if (!rs.next()) {
                        println("No se encontró la reparación.")
                        return
                    }
                    println("Reparación encontrada: ${rs.getString("matricula")} - ${rs.getString("descripcion")}")
                }
            }
            val tieneRelaciones = conn.prepareStatement("SELECT 1 FROM reparar WHERE id_reparacion = ?").use { stmt ->
                stmt.setInt(1, idReparacion)
                stmt.executeQuery().use { it.next() }
            }

            if (tieneRelaciones) {
                println("AVISO: Esta reparación tiene registros en la tabla 'reparar' que también se borrarán.")
            }

            println("¿Seguro que quieres eliminarlo? (S/N):")
            if (readln().trim().uppercase() == "S") {
                if (tieneRelaciones) {
                    conn.prepareStatement("DELETE FROM reparar WHERE id_reparacion = ?").use {
                        it.setInt(1, idReparacion)
                        it.executeUpdate()
                    }
                }
                conn.prepareStatement("DELETE FROM reparaciones WHERE id_reparacion = ?").use {
                    it.setInt(1, idReparacion)
                    it.executeUpdate()
                }
                println("Reparación eliminada correctamente.")
            } else {
                println("Operación cancelada.")
            }
        }
    }
}