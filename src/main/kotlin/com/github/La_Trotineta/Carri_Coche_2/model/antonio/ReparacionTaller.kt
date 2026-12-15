package com.github.La_Trotineta.Carri_Coche_2.model.antonio

import com.github.La_Trotineta.Carri_Coche_2.model.santiago.Taller

/**
 * @author Antonio de la torre Gimenez
 * Entidad: ReparacionTaller
 */
data class ReparacionTaller(
    var id_reparacion: Int = 0,
    var id_taller: Int = 0,
    var cantidad: Int = 1,
    var reparacion: Reparacion? = null,
    var taller: Taller? = null
)