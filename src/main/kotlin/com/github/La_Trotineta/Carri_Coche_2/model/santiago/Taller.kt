package com.github.La_Trotineta.Carri_Coche_2.model.santiago

data class Taller(
    var id_taller: Int,
    var nombre: String,
    var ciudad: String,
    var propietario: String,
    var precioReparacion: Double,
    var rutaImagen: String = ""
)