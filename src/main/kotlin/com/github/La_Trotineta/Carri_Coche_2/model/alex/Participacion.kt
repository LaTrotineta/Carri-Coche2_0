package com.github.La_Trotineta.Carri_Coche_2.model.alex

data class Participacion(
    val id_circuito: Int = 0,
    val id_piloto: Int = 0,
    val puntos_obtenidos: Int = 0,
    val circuito: Circuito? = null,
    val piloto: Piloto? = null
)