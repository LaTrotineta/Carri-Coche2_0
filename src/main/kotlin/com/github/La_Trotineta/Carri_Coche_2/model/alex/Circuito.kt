package com.github.La_Trotineta.Carri_Coche_2.model.alex

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */

data class Circuito(
    val id_circuito: Int,
    var nombre: String,
    var pais: String,
    var curvas: Int,
    var longitud: Double,
    var rutaImagen: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Circuito

        if (id_circuito != other.id_circuito) return false
        if (curvas != other.curvas) return false
        if (longitud != other.longitud) return false
        if (nombre != other.nombre) return false
        if (pais != other.pais) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id_circuito
        result = 31 * result + curvas
        result = 31 * result + longitud.hashCode()
        result = 31 * result + nombre.hashCode()
        result = 31 * result + pais.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}