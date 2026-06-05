package com.arquitecturapoyo.bridge;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.DoubleByReference;
import com.sun.jna.ptr.IntByReference;
import java.util.Arrays;
import java.util.List;

/**
 * Interfaz JNA para cargar la librería dinámica Calculocostos.
 */
public interface CalculocostosLibrary extends Library {
    // Carga la librería. JNA buscará "libCalculocostos.so" (en Unix) o "Calculocostos.dll" (en Windows)
    CalculocostosLibrary INSTANCE = Native.load("Calculocostos", CalculocostosLibrary.class);

    // Mapeo de la estructura C 'Costo'
    public static class Costo extends Structure {
        public byte[] nombre = new byte[100];
        public int tipo;           // 0 = Directo, 1 = Indirecto
        public double monto;
        public Pointer siguiente;  // Puntero genérico para evitar recursión infinita

        public Costo() {
            super();
        }

        public Costo(Pointer p) {
            super(p);
            read(); // Carga de la memoria nativa
        }

        public Costo.ByReference getSiguiente() {
            if (siguiente == null) return null;
            return new Costo.ByReference(siguiente);
        }

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("nombre", "tipo", "monto", "siguiente");
        }

        public String getNombre() {
            int len = 0;
            while (len < nombre.length && nombre[len] != 0) {
                len++;
            }
            return new String(nombre, 0, len);
        }

        public static class ByReference extends Costo implements Structure.ByReference {
            public ByReference() {
                super();
            }

            public ByReference(Pointer p) {
                super(p);
            }
        }
    }

    /* --- Declaraciones que mapean exactamente a Calculocostos.h --- */
    Costo.ByReference crear_costo(String nombre, int tipo, double monto);
    Costo.ByReference agregar_costo(Costo.ByReference cabeza, String nombre, int tipo, double monto);
    Costo.ByReference eliminar_costo(Costo.ByReference cabeza, int indice, IntByReference exito);
    void calcular_totales(Costo.ByReference cabeza, DoubleByReference total_directo, DoubleByReference total_indirecto);
    void liberar_lista(Costo.ByReference cabeza);
    int obtener_cantidad(Costo.ByReference cabeza);
    Costo.ByReference obtener_costo_por_indice(Costo.ByReference cabeza, int indice);
}
