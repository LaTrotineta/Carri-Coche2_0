package com.github.La_Trotineta.Carri_Coche2_0.model

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

data class Mecanico(
    val id_mecanico: Int,
    val nombre: String,
    val especialidad: String,
    val experiencia : Int,
    val tarifaHora: Double,
    var rutaImagen: String = ""
)