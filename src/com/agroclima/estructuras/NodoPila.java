package com.agroclima.estructuras;

import com.agroclima.modelos.RegistroClimatico;

/**
 * Nodo enlazado de una pila de registros climáticos.
 */
public class NodoPila {
    private RegistroClimatico dato;
    private NodoPila siguiente;

    /**
     * Crea un nodo con el dato indicado y sin sucesor.
     *
     * @param dato registro climático almacenado
     * Complejidad temporal: O(1).
     */
    public NodoPila(RegistroClimatico dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el registro almacenado.
     *
     * @return registro climático del nodo
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico getDato() {
        return dato;
    }

    /**
     * Reemplaza el registro almacenado.
     *
     * @param dato nuevo registro climático
     * Complejidad temporal: O(1).
     */
    public void setDato(RegistroClimatico dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el nodo sucesor.
     *
     * @return nodo siguiente o {@code null} si no existe
     * Complejidad temporal: O(1).
     */
    public NodoPila getSiguiente() {
        return siguiente;
    }

    /**
     * Actualiza el nodo sucesor.
     *
     * @param siguiente nuevo nodo sucesor
     * Complejidad temporal: O(1).
     */
    public void setSiguiente(NodoPila siguiente) {
        this.siguiente = siguiente;
    }
}
