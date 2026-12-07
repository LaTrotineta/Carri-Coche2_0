package com.github.La_Trotineta.Carri_Coche_2

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration
import org.springframework.boot.runApplication

@SpringBootApplication(exclude = [DataSourceAutoConfiguration::class])
class CarriCoche_2Application

fun main(args: Array<String>) {
	runApplication<CarriCoche_2Application>(*args)
}
