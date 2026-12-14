package com.github.La_Trotineta.Carri_Coche_2.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class MenusController {
    @GetMapping("/entidadesSantiago")
    fun redireccionarSubmenuAlex(): String {
        return "redirect:submenus/Santiago.html"
    }

    @GetMapping("/entidadesJunfeng")
    fun redireccionarSubmenuJunfeng(): String {
        return "redirect:submenus/Junfeng.html"
    }

    @GetMapping("/entidadesAntonio")
    fun redireccionarAntonio(): String {
        return "redirect:submenus/Antonio.html"
    }

    @GetMapping("/entidadesAlex")
    fun redireccionarAlex(): String {
        return "redirect:submenus/Alex.html"
    }
}