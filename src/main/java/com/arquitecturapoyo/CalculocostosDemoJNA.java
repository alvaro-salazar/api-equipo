package com.arquitecturapoyo;

import com.arquitecturapoyo.bridge.CalculocostosLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.DoubleByReference;
import com.sun.jna.ptr.IntByReference;

/**
 * Ejemplo de cómo integrar la librería C Calculocostos en Java utilizando JNA.
 * Al estar dentro del proyecto Maven, el IDE resolverá automáticamente los imports de JNA.
 */
public class CalculocostosDemoJNA {

    public static void main(String[] args) {
        System.out.println("--- DEMO DE INTEGRACIÓN JNA (CALCULO DE COSTOS) ---");

        CalculocostosLibrary.Costo.ByReference lista = null;

        // Agregar costos usando la librería C
        System.out.println("Agregando costos desde Java...");
        lista = CalculocostosLibrary.INSTANCE.agregar_costo(lista, "Licencia de Base de Datos", 1, 1500.00); // Indirecto
        lista = CalculocostosLibrary.INSTANCE.agregar_costo(lista, "Desarrollador Senior", 0, 4500.00);      // Directo
        lista = CalculocostosLibrary.INSTANCE.agregar_costo(lista, "Servidor de Producción Cloud", 1, 800.50); // Indirecto
        lista = CalculocostosLibrary.INSTANCE.agregar_costo(lista, "Diseñador UX/UI", 0, 3200.00);            // Directo

        // Obtener cantidad de elementos
        int cantidad = CalculocostosLibrary.INSTANCE.obtener_cantidad(lista);
        System.out.println("Total de elementos agregados: " + cantidad);

        // Listar y recorrer elementos desde Java a través del puntero de la estructura enlazada
        System.out.println("\nRecorriendo lista desde Java:");
        CalculocostosLibrary.Costo.ByReference actual = lista;
        int idx = 1;
        while (actual != null) {
            System.out.printf(" %d. %s - Tipo: %s - Monto: %.2f\n",
                    idx++,
                    actual.getNombre(),
                    (actual.tipo == 0 ? "Directo" : "Indirecto"),
                    actual.monto);
            actual = actual.getSiguiente();
        }

        // Calcular totales usando la librería C
        DoubleByReference totalDirecto = new DoubleByReference(0.0);
        DoubleByReference totalIndirecto = new DoubleByReference(0.0);
        CalculocostosLibrary.INSTANCE.calcular_totales(lista, totalDirecto, totalIndirecto);
        System.out.println("\nTotales Calculados por C:");
        System.out.printf("  Total Directos:   %.2f\n", totalDirecto.getValue());
        System.out.printf("  Total Indirectos: %.2f\n", totalIndirecto.getValue());
        System.out.printf("  Total del Proyecto: %.2f\n", totalDirecto.getValue() + totalIndirecto.getValue());

        // Eliminar un elemento
        System.out.println("\nEliminando costo número 3 (Servidor de Producción Cloud)...");
        IntByReference exito = new IntByReference(0);
        lista = CalculocostosLibrary.INSTANCE.eliminar_costo(lista, 3, exito);
        if (exito.getValue() == 1) {
            System.out.println("Elemento eliminado exitosamente.");
        } else {
            System.out.println("No se pudo eliminar el elemento.");
        }

        // Mostrar cantidad final
        cantidad = CalculocostosLibrary.INSTANCE.obtener_cantidad(lista);
        System.out.println("Total de elementos final: " + cantidad);

        // Liberar la memoria asignada en el lado de C para evitar fugas de memoria (Memory Leaks)
        System.out.println("\nLiberando memoria nativa de C...");
        CalculocostosLibrary.INSTANCE.liberar_lista(lista);
        System.out.println("Memoria liberada. Fin del programa.");
    }
}
