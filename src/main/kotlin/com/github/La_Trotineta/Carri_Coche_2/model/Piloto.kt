package com.github.La_Trotineta.Carri_Coche_2.model

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
data class Piloto (
    val id_piloto: Int? = null,
    var nombre: String,
    var escuderia: String,
    var nacionalidad: String,
    var puntos: Int = 0,
    var rutaImagen: String = ""
)
