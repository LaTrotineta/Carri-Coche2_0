package com.github.La_Trotineta.Carri_Coche_2.service.alex

import com.github.La_Trotineta.Carri_Coche_2.dao.alex.GestorMecanicoCircuitoDAO
import com.github.La_Trotineta.Carri_Coche_2.model.alex.MecanicoCircuito
import com.github.La_Trotineta.Carri_Coche_2.model.antonio.Mecanico
import org.springframework.stereotype.Service

@Service
class MecanicoCircuitoService(
    private val mecanicoCircuitoDAO: GestorMecanicoCircuitoDAO
) {
    fun listar(): List<MecanicoCircuito> = mecanicoCircuitoDAO.listarAsignaciones()

    fun listarMecanicos(): List<Mecanico> = mecanicoCircuitoDAO.listarMecanicosDisponibles()

    fun buscar(idCircuito: Int, idMecanico: Int): MecanicoCircuito? =
        mecanicoCircuitoDAO.consultarAsignacion(idCircuito, idMecanico)

    fun guardar(asignacion: MecanicoCircuito) {
        mecanicoCircuitoDAO.registrarAsignacion(
            idCircuito = asignacion.id_circuito,
            idMecanico = asignacion.id_mecanico,
            horasTrabajadas = asignacion.horas_trabajadas
        )
    }

    fun borrar(idCircuito: Int, idMecanico: Int) {
        mecanicoCircuitoDAO.eliminarAsignacion(idCircuito, idMecanico)
    }
}