package com.github.La_Trotineta.Carri_Coche_2.model.alex

/**
 * @author Alexander Juan Drago
 * Entidad:Circuitos,Piloto
 */
data class Piloto(
    val id_piloto: Int? = null,
    var nombre: String,
    var escuderia: String,
    var nacionalidad: String,
    var puntos: Int = 0,
    var rutaImagen: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Piloto

        if (id_piloto != other.id_piloto) return false
        if (puntos != other.puntos) return false
        if (nombre != other.nombre) return false
        if (escuderia != other.escuderia) return false
        if (nacionalidad != other.nacionalidad) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id_piloto.hashCode()
        result = 31 * result + puntos
        result = 31 * result + nombre.hashCode()
        result = 31 * result + escuderia.hashCode()
        result = 31 * result + nacionalidad.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}
