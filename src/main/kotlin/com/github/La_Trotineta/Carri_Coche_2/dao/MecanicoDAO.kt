package com.github.La_Trotineta.Carri_Coche_2.dao

import com.github.La_Trotineta.Carri_Coche_2.conexion.conectarBD
import com.github.La_Trotineta.Carri_Coche_2.model.Mecanico

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

object MecanicosDAO {
    fun listarMecanicos(): List<Mecanico> {
        val lista = mutableListOf<Mecanico>()
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM mecanicos").use { rs ->
                    while (rs.next()) {
                        lista.add(
                            Mecanico(
                                id_mecanico = rs.getInt("id_mecanico"),
                                nombre = rs.getString("nombre_mecanico"),
                                especialidad = rs.getString("especialidad"),
                                experiencia = rs.getInt("experiencia"),
                                tarifaHora = rs.getDouble("tarifa")
                            )
                        )
                    }
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        for (mecanicos in lista){
            println("ID: ${mecanicos.id_mecanico}, " +
                    "Nombre: ${mecanicos.nombre}, " +
                    "Especialidad: ${mecanicos.especialidad}, " +
                    "Experiencia: ${mecanicos.experiencia}, " +
                    "Tarifa: ${mecanicos.tarifaHora} ")
        }
        return lista
    }

    fun insertarMecanico(mecanico: Mecanico) {
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO mecanicos(nombre_mecanico, especialidad, experiencia, tarifa) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, mecanico.nombre)
                pstmt.setString(2, mecanico.especialidad)
                pstmt.setInt(3, mecanico.experiencia)
                pstmt.setDouble(4, mecanico.tarifaHora)
                pstmt.executeUpdate()
                println("Mecanico '${mecanico.nombre}' insertado con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun actualizarMecanico(mecanico: Mecanico) {
        if (mecanico.id_mecanico == null) {
            println("No se puede actualizar un mecanico sin id.")
            return
        }
        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE mecanicos SET nombre_mecanico = ?, especialidad = ?, experiencia = ?, tarifa = ? WHERE id_mecanico = ?"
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
        } ?: println("No se pudo establecer la conexión.")
    }

    fun modificarMecanico(){
        var idMecanico = 0
        var idValido = false

        do {
            println("Introduce el ID del mecánico a modificar")
            val bandera = readln().toIntOrNull()
            if (bandera == null) {
                println("Error, ID no valida")
            } else {
                conectarBD()?.use { conn ->
                    conn.prepareStatement("SELECT nombre_mecanico FROM mecanicos WHERE id_mecanico = ?").use { stmt ->
                        stmt.setInt(1, bandera)
                        stmt.executeQuery().use { rs ->
                            if (!rs.next()) {
                                println("No se encontró al mecanico")
                            } else {
                                println("Mecanico: ${rs.getString("nombre_mecanico")}")
                                idMecanico = bandera
                                idValido = true
                            }
                        }
                    }
                } ?: return
            }
        } while (!idValido)



        println("Nuevo nombre del mecanico")
        val nombre = readLine()!!
        println("Especialidad del Mecanico: ")
        val especialidad = readLine()!!
        println("Experiencia del mecanico [años]")
        var experiencia = readln().toIntOrNull()
        while (experiencia == null) {
            println("Error, experiencia del Mecanico no valida")
            experiencia = readLine()!!.toIntOrNull()
        }
        println("Tarfia del mecanico: ")
        var tarifa = readln().toDoubleOrNull()
        while (tarifa == null) {
            println("Error, tarifa del Mecanico no valida")
            tarifa = readLine()!!.toDoubleOrNull()
        }
        val mecanicoModificado = Mecanico(idMecanico, nombre, especialidad, experiencia, tarifa)
        actualizarMecanico(mecanicoModificado)
        println("Mecanico actualizado")
    }

    fun eliminarMecanico() {
        var idMecanico: Int?
        do {
            println("Introduce el ID del mecánico a eliminar:")
            idMecanico = readln().toIntOrNull()
        } while (idMecanico == null)

        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT nombre_mecanico FROM mecanicos WHERE id_mecanico = ?").use { stmt ->
                stmt.setInt(1, idMecanico)
                stmt.executeQuery().use { rs ->
                    if (!rs.next()) {
                        println("No se encontró el mecánico.")
                        return
                    }
                    println("Mecánico encontrado: ${rs.getString("nombre_mecanico")}")
                }
            }

            val tieneRelaciones = conn.prepareStatement("SELECT 1 FROM reparar WHERE id_mecanico = ?").use { stmt ->
                stmt.setInt(1, idMecanico)
                stmt.executeQuery().use { it.next() }
            }

            if (tieneRelaciones) {
                println("AVISO: Este mecánico tiene registros en la tabla 'reparar' que también se borrarán.")
            }

            println("¿Seguro que quieres elimanarlo? (S/N):")
            if (readln().trim().uppercase() == "S") {
                if (tieneRelaciones) {
                    conn.prepareStatement("DELETE FROM reparar WHERE id_mecanico = ?").use {
                        it.setInt(1, idMecanico)
                        it.executeUpdate()
                    }
                }
                conn.prepareStatement("DELETE FROM mecanicos WHERE id_mecanico = ?").use {
                    it.setInt(1, idMecanico)
                    it.executeUpdate()
                }
                println("Mecánico eliminado correctamente.")
            } else {
                println("Operación cancelada.")
            }
        }
    }
}