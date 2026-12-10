package com.github.La_Trotineta.Carri_Coche_2.conexion

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
/*
@author Alexander Juan
Entidad: Circuito, Piloto y Participacion
*/
const val URL_BD = "jdbc:mysql://localhost/carri_coche2"
fun conectarBD(): Connection? {
    return try {
        DriverManager.getConnection(URL_BD)
    } catch (e: SQLException) {
        e.printStackTrace()
        null
    }
}