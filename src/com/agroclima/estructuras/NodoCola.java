package com.agroclima.estructuras;

import com.agroclima.modelos.ReporteAgricola;

/**
 * Nodo enlazado de una cola de reportes agrícolas.
 */
public class NodoCola {
    private ReporteAgricola dato;
    private NodoCola siguiente;

    /**
     * Crea un nodo con el reporte indicado y sin sucesor.
     *
     * @param dato reporte agrícola almacenado
     * Complejidad temporal: O(1).
     */
    public NodoCola(ReporteAgricola dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el reporte almacenado.
     *
     * @return reporte agrícola del nodo
     * Complejidad temporal: O(1).
     */
    public ReporteAgricola getDato() {
        return dato;
    }

    /**
     * Reemplaza el reporte almacenado.
     *
     * @param dato nuevo reporte agrícola
     * Complejidad temporal: O(1).
     */
    public void setDato(ReporteAgricola dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el nodo sucesor.
     *
     * @return nodo siguiente o {@code null} si no existe
     * Complejidad temporal: O(1).
     */
    public NodoCola getSiguiente() {
        return siguiente;
    }

    /**
     * Actualiza el nodo sucesor.
     *
     * @param siguiente nuevo nodo sucesor
     * Complejidad temporal: O(1).
     */
    public void setSiguiente(NodoCola siguiente) {
        this.siguiente = siguiente;
    }
}
