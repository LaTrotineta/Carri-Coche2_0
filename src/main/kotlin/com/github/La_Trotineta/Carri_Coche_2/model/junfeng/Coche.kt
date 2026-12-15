package com.github.La_Trotineta.Carri_Coche_2.model.junfeng

/**
 * @author Junfeng
 * Entidad: Coche
 *
 * @param matricula
 * @param modelo
 * @param marca
 * @param potencia
 * @param consumo
 */

data class Coche(
    val matricula: String,
    var modelo: String,
    var marca: String,
    var potencia: Int,
    var consumo: Double,
    var rutaImagen: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Coche

        if (potencia != other.potencia) return false
        if (consumo != other.consumo) return false
        if (matricula != other.matricula) return false
        if (modelo != other.modelo) return false
        if (marca != other.marca) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = potencia
        result = 31 * result + consumo.hashCode()
        result = 31 * result + matricula.hashCode()
        result = 31 * result + modelo.hashCode()
        result = 31 * result + marca.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}