package com.vidasana.sismed.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UsuariosPageController {

    @GetMapping("/usuarios")
    public String usuarios() {
        return "usuarios";
    }
}
