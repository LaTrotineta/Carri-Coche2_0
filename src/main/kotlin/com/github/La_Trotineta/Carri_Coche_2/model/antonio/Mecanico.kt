package com.github.La_Trotineta.Carri_Coche_2.model.antonio

/**
 *
 * @author Antonio de la torre Gimenez
 * Entidad: Mecanicos
 *
 * */

data class Mecanico(
    val id_mecanico: Int,
    val nombre: String,
    val especialidad: String,
    val experiencia: Int,
    val tarifaHora: Double,
    var rutaImagen: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Mecanico

        if (id_mecanico != other.id_mecanico) return false
        if (experiencia != other.experiencia) return false
        if (tarifaHora != other.tarifaHora) return false
        if (nombre != other.nombre) return false
        if (especialidad != other.especialidad) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id_mecanico
        result = 31 * result + experiencia
        result = 31 * result + tarifaHora.hashCode()
        result = 31 * result + nombre.hashCode()
        result = 31 * result + especialidad.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}