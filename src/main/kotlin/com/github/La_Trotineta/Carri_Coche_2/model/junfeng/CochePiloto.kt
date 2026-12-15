package com.github.La_Trotineta.Carri_Coche_2.model.junfeng

import com.github.La_Trotineta.Carri_Coche_2.model.alex.Piloto

/**
 * @author Junfeng
 * Entidad: CochePiloto (relación Coche <-> Piloto, tabla coche_pilotos)
 *
 * @param matricula matrícula del coche
 * @param idPiloto id del piloto
 * @param cantidad cantidad asociada a la relación
 * @param coche coche completo (solo lectura, se rellena en las consultas)
 * @param piloto piloto completo (solo lectura, se rellena en las consultas)
 */
data class CochePiloto(
    val matricula: String = "",
    val idPiloto: Int = 0,
    var cantidad: Int = 0,
    val coche: Coche? = null,
    val piloto: Piloto? = null
)
