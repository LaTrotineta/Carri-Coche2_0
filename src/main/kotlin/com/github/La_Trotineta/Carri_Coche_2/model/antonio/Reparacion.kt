package com.github.La_Trotineta.Carri_Coche_2.model.antonio

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparacion
 */
data class Reparacion(
    val id_reparacion: Int = 0,
    var matricula: String = "",
    var descripcion: String = "",
    var fecha_entrada: String = "",
    var estado: Estado = Estado.PENDIENTE,
    var coste_total: Double = 0.0,
    var rutaImagen: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Reparacion

        if (id_reparacion != other.id_reparacion) return false
        if (coste_total != other.coste_total) return false
        if (matricula != other.matricula) return false
        if (descripcion != other.descripcion) return false
        if (fecha_entrada != other.fecha_entrada) return false
        if (estado != other.estado) return false
        if (!rutaImagen.contentEquals(other.rutaImagen)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id_reparacion
        result = 31 * result + coste_total.hashCode()
        result = 31 * result + matricula.hashCode()
        result = 31 * result + descripcion.hashCode()
        result = 31 * result + fecha_entrada.hashCode()
        result = 31 * result + estado.hashCode()
        result = 31 * result + (rutaImagen?.contentHashCode() ?: 0)
        return result
    }
}