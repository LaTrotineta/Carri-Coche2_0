package com.github.La_Trotineta.Carri_Coche_2.model.antonio

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

data class Reparacion(
    val id_reparacion: Int,
    val matricula: String,
    val descripcion: String,
    val fecha_entrada: String,
    val estado: String = "PENDIENTE",
    val coste_total: Double = 0.0,
    var rutaImagen: String = ""
)