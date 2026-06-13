package com.arquitecturapoyo.service;

import com.arquitecturapoyo.bridge.CalculocostosLibrary;
import com.sun.jna.ptr.DoubleByReference;
import com.sun.jna.ptr.IntByReference;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Servicio Spring Boot que envuelve las llamadas nativas JNA.
 * Gestiona el puntero de la cabeza de la lista enlazada y expone las
 * operaciones a la capa de presentación.
 */
@Service
public class CalculocostosService {

    // Puntero enlazado a la cabeza de la lista enlazada en memoria de C
    private CalculocostosLibrary.Costo.ByReference cabeza = null;

    /**
     * Agrega un nuevo costo nativo.
     */
    public synchronized void agregarCosto(String nombre, int tipo, double monto) {
        cabeza = CalculocostosLibrary.INSTANCE.agregar_costo(cabeza, nombre, tipo, monto);
    }

    /**
     * Elimina un costo por índice. Retorna true si tuvo éxito.
     */
    public synchronized boolean eliminarCosto(int indice) {
        IntByReference exito = new IntByReference(0);
        cabeza = CalculocostosLibrary.INSTANCE.eliminar_costo(cabeza, indice, exito);
        return exito.getValue() == 1;
    }

    /**
     * Obtiene el listado de costos convertidos a estructuras Java para JSON.
     */
    public synchronized List<Map<String, Object>> listarCostos() {
        List<Map<String, Object>> result = new ArrayList<>();
        CalculocostosLibrary.Costo.ByReference actual = cabeza;
        int idx = 1;
        while (actual != null) {
            result.add(Map.of(
                "indice", idx++,
                "nombre", actual.getNombre(),
                "tipo", actual.tipo == 0 ? "Directo" : "Indirecto",
                "monto", actual.monto
            ));
            actual = actual.getSiguiente();
        }
        return result;
    }

    /**
     * Calcula los totales llamando a la biblioteca C.
     */
    public synchronized Map<String, Double> obtenerTotales() {
        DoubleByReference totalDirecto = new DoubleByReference(0.0);
        DoubleByReference totalIndirecto = new DoubleByReference(0.0);
        CalculocostosLibrary.INSTANCE.calcular_totales(cabeza, totalDirecto, totalIndirecto);
        
        double directo = totalDirecto.getValue();
        double indirecto = totalIndirecto.getValue();
        return Map.of(
            "totalDirectos", directo,
            "totalIndirectos", indirecto,
            "totalProyecto", directo + indirecto
        );
    }

    /**
     * Libera la memoria de la lista nativa.
     */
    public synchronized void liberarLista() {
        if (cabeza != null) {
            CalculocostosLibrary.INSTANCE.liberar_lista(cabeza);
            cabeza = null;
        }
    }

    /**
     * Retorna la cantidad de elementos de la lista nativa.
     */
    public synchronized int obtenerCantidad() {
        return CalculocostosLibrary.INSTANCE.obtener_cantidad(cabeza);
    }

    /**
     * Gancho del ciclo de vida de Spring para liberar la memoria nativa
     * cuando se apague el contenedor/servicio y evitar Memory Leaks.
     */
    @PreDestroy
    public void onDestroy() {
        System.out.println("Destruyendo servicio: Liberando memoria nativa de costos...");
        liberarLista();
    }
}
