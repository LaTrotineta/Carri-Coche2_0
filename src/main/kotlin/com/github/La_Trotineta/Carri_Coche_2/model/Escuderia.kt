package com.github.La_Trotineta.Carri_Coche_2.model

data class Escuderia(
    val idEscuderia: Int?,
    var nombre: String,
    var pais: String,
    var anioFundacion: Int,
    var presupuesto: Double
) {
    override fun toString(): String {
        return "- id='$idEscuderia' nombre='$nombre', pais='$pais', anioFundacion=$anioFundacion, presupuesto=$presupuesto"
    }
}