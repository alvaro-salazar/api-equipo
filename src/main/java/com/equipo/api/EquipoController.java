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

    // Rama: feature/ruben-garzon

    // Rama: feature/sebastianG
    // ─────────────────────────────────────────────────────────────────
    
    @GetMapping("/ruben-garzon")
    public String saludoB() {
        return "Hola, soy ruben-garzon y este es mi endpoint.";

    // Rama: feature/tu-nombre
    // ─────────────────────────────────────────────────────────────────
    
    @GetMapping("/Andrey")
    public String saludoB() {
        return "Hola, soy Andrey y este es mi endpoint.";

    }

    @GetMapping("/Sebastian")
    public String saludoA() {
        return "Hola, soy Sebastian y este es mi endpoint.";
    }
}
