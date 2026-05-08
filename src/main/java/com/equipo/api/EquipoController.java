package com.equipo.api;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/equipo")
public class EquipoController {

    // Endpoint base — no modificar
    @GetMapping
    public List<String> integrantes() {
        return List.of("Equipo listo. Cada integrante agrega su endpoint abajo.");
    }

    // ─────────────────────────────────────────────────────────────────
    // ZONA DE TRABAJO DEL EQUIPO
    // Cada integrante del equipo agrega su método en esta sección.
    // Rama: feature/tu-nombre
    // ─────────────────────────────────────────────────────────────────
<<<<<<< HEAD
    @GetMapping("Yeison-Carmona")
    public String saludo() {
        return "Hola, soy Yeison y este es mi endpoint.";
    }


}
=======
    // ─────────────────────────────────────────────────────────────────
    // ZONA DE TRABAJO DEL EQUIPO
    // ─────────────────────────────────────────────────────────────────

    @GetMapping("/Juan-Esteban-Rodriguez")
    public String saludo() {
        return "Hola, soy Juan-Esteban-Rodriguez y este es mi endpoint.";
    }

}



>>>>>>> origin/develop
