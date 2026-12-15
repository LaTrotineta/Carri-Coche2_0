package com.github.La_Trotineta.Carri_Coche_2.model.alex

import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico

data class MecanicoCircuito(
    var id_circuito: Int = 0,
    var id_mecanico: Int = 0,
    var horas_trabajadas: Int = 0,
    var circuito: Circuito? = null,
    var mecanico: Mecanico? = null
)