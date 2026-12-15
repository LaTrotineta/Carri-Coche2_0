package com.github.La_Trotineta.Carri_Coche_2.model.junfeng

/**
 * @author Junfeng
 * Entidad: CocheEscuderia (relación Coche <-> Escudería, tabla coche_escuderia)
 *
 * @param matricula matrícula del coche
 * @param idEscuderia id de la escudería
 * @param duracion duración asociada a la relación
 * @param coche coche completo (solo lectura, se rellena en las consultas)
 * @param escuderia escudería completa (solo lectura, se rellena en las consultas)
 */
data class CocheEscuderia(
    val matricula: String = "",
    val idEscuderia: Int = 0,
    var duracion: Int = 0,
    val coche: Coche? = null,
    val escuderia: Escuderia? = null
)
