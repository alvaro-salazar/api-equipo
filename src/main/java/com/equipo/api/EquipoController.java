package com.equipo.api;

import org.springframework.web.bind.annotation.GetMapping;

@GetMapping("Steven")
    public String saludo3() {
        return "Hola, soy Steven y este es mi endpoint.";
    }

    // ─────────────────────────────────────────────────────────────────
    // ZONA DE TRABAJO DEL EQUIPO
    // ─────────────────────────────────────────────────────────────────

    @GetMapping("/Juan-Esteban-Rodriguez")
    public String saludo2() {
        return "Hola, soy Juan-Esteban-Rodriguez y este es mi endpoint.";
    }

}




