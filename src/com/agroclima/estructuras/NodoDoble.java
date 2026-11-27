package com.agroclima.estructuras;

import com.agroclima.modelos.RegistroClimatico;

/**
 * Nodo bidireccional de la lista de olas de calor.
 */
public class NodoDoble {
    private RegistroClimatico dato;
    private NodoDoble anterior;
    private NodoDoble siguiente;

    /**
     * Crea un nodo con el dato indicado y enlaces inicialmente nulos.
     *
     * @param dato registro climático almacenado
     * Complejidad temporal: O(1).
     */
    public NodoDoble(RegistroClimatico dato) {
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
     * Obtiene el nodo predecesor.
     *
     * @return nodo anterior o {@code null} si no existe
     * Complejidad temporal: O(1).
     */
    public NodoDoble getAnterior() {
        return anterior;
    }

    /**
     * Actualiza el nodo predecesor.
     *
     * @param anterior nuevo nodo anterior
     * Complejidad temporal: O(1).
     */
    public void setAnterior(NodoDoble anterior) {
        this.anterior = anterior;
    }

    /**
     * Obtiene el nodo sucesor.
     *
     * @return nodo siguiente o {@code null} si no existe
     * Complejidad temporal: O(1).
     */
    public NodoDoble getSiguiente() {
        return siguiente;
    }

    /**
     * Actualiza el nodo sucesor.
     *
     * @param siguiente nuevo nodo siguiente
     * Complejidad temporal: O(1).
     */
    public void setSiguiente(NodoDoble siguiente) {
        this.siguiente = siguiente;
    }
}
