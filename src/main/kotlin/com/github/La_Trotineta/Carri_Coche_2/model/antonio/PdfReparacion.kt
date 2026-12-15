package com.github.La_Trotineta.Carri_Coche_2.model.antonio

data class PdfReparacion(
    var matricula: String,
    var descripcion: String,
    var fecha_entrada: String,
    var estado: String = Estado.PENDIENTE.valorCSV,
    var coste_total: Double = 0.0,
)
