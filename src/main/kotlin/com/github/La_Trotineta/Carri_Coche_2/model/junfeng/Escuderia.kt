package com.github.La_Trotineta.Carri_Coche_2.model.junfeng

data class Escuderia(
    val idEscuderia: Int,
    var nombre: String,
    var pais: String,
    var anioFundacion: Int,
    var presupuesto: Double,
    var rutaImagen: ByteArray? = null
) {
    override fun toString(): String {
        return "- id='$idEscuderia' nombre='$nombre', pais='$pais', anioFundacion=$anioFundacion, presupuesto=$presupuesto"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Escuderia

        if (idEscuderia != other.idEscuderia) return false
        if (anioFundacion != other.anioFundacion) return false
        if (presupuesto != other.presupuesto) return false
        if (nombre != other.nombre) return false
        if (pais != other.pais) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = idEscuderia.hashCode()
        result = 31 * result + anioFundacion
        result = 31 * result + presupuesto.hashCode()
        result = 31 * result + nombre.hashCode()
        result = 31 * result + pais.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}