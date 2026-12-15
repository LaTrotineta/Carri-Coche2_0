package com.github.La_Trotineta.Carri_Coche_2.model.antonio

/**
 * @author Antonio de la torre Gimenez
 * Entidad: Reparar (Reparacion - Mecanico)
 */
data class Reparar(
    val id_reparacion: Int = 0,
    val id_mecanico: Int = 0,
    val cantidad: Int = 1,
    val reparacion: Reparacion? = null,
    val mecanico: Mecanico? = null
)