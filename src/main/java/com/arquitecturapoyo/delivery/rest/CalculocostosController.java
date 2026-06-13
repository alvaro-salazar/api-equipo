package com.arquitecturapoyo.delivery.rest;

import com.arquitecturapoyo.service.CalculocostosService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

/**
 * REST Controller que expone las acciones de la librería C vía HTTP GET.
 */
@RestController
@RequestMapping("/api/v1/costos")
public class CalculocostosController {

    private final CalculocostosService service;

    public CalculocostosController(CalculocostosService service) {
        this.service = service;
    }

    /**
     * GET /api/v1/costos/agregar?nombre=BaseDatos&tipo=1&monto=1500.5
     */
    @GetMapping("/agregar")
    public ResponseEntity<Map<String, Object>> agregar(
            @RequestParam String nombre,
            @RequestParam int tipo,
            @RequestParam double monto) {
        
        if (tipo != 0 && tipo != 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "El tipo debe ser 0 (Directo) o 1 (Indirecto)"));
        }
        if (monto < 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "El monto debe ser mayor o igual a cero"));
        }

        service.agregarCosto(nombre, tipo, monto);
        return ResponseEntity.ok(Map.of(
            "mensaje", "Costo agregado exitosamente",
            "nombre", nombre,
            "tipo", tipo == 0 ? "Directo" : "Indirecto",
            "monto", monto
        ));
    }

    /**
     * GET /api/v1/costos/eliminar?indice=2
     */
    @GetMapping("/eliminar")
    public ResponseEntity<Map<String, Object>> eliminar(@RequestParam int indice) {
        if (indice < 1) {
            return ResponseEntity.badRequest().body(Map.of("error", "El índice debe ser mayor o igual a 1"));
        }

        boolean exito = service.eliminarCosto(indice);
        if (exito) {
            return ResponseEntity.ok(Map.of("mensaje", "Costo en índice " + indice + " eliminado exitosamente"));
        } else {
            return ResponseEntity.status(404).body(Map.of("error", "No se encontró ningún costo con el índice " + indice));
        }
    }

    /**
     * GET /api/v1/costos/listar
     */
    @GetMapping("/listar")
    public ResponseEntity<List<Map<String, Object>>> listar() {
        return ResponseEntity.ok(service.listarCostos());
    }

    /**
     * GET /api/v1/costos/totales
     */
    @GetMapping("/totales")
    public ResponseEntity<Map<String, Double>> totales() {
        return ResponseEntity.ok(service.obtenerTotales());
    }

    /**
     * GET /api/v1/costos/liberar
     */
    @GetMapping("/liberar")
    public ResponseEntity<Map<String, String>> liberar() {
        service.liberarLista();
        return ResponseEntity.ok(Map.of("mensaje", "Lista enlazada nativa C liberada en memoria"));
    }
}
