package com.github.La_Trotineta.Carri_Coche_2.dao

import org.springframework.stereotype.Repository
import javax.sql.DataSource

@Repository
class GestorPiezaCocheDAO (val dataSource: DataSource) {
    private fun agregarCocheAPieza(coche_id : Int, pieza_id : Int ) {

    }
}