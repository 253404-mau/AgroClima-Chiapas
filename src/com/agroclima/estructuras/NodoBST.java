package com.agroclima.estructuras;

import com.agroclima.modelos.RegistroClimatico;

/**
 * Nodo de un árbol binario de búsqueda de registros climáticos.
 */
public class NodoBST {
    private RegistroClimatico dato;
    private NodoBST izquierdo;
    private NodoBST derecho;

    /**
     * Crea un nodo hoja con el registro indicado.
     *
     * @param dato registro climático almacenado
     * Complejidad temporal: O(1).
     */
    public NodoBST(RegistroClimatico dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el registro almacenado.
     *
     * @return registro climático
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico getDato() {
        return dato;
    }

    /**
     * Actualiza el registro almacenado.
     *
     * @param dato nuevo registro
     * Complejidad temporal: O(1).
     */
    public void setDato(RegistroClimatico dato) {
        this.dato = dato;
    }

    /**
     * Obtiene el hijo izquierdo.
     *
     * @return nodo izquierdo o {@code null}
     * Complejidad temporal: O(1).
     */
    public NodoBST getIzquierdo() {
        return izquierdo;
    }

    /**
     * Actualiza el hijo izquierdo.
     *
     * @param izquierdo nuevo hijo izquierdo
     * Complejidad temporal: O(1).
     */
    public void setIzquierdo(NodoBST izquierdo) {
        this.izquierdo = izquierdo;
    }

    /**
     * Obtiene el hijo derecho.
     *
     * @return nodo derecho o {@code null}
     * Complejidad temporal: O(1).
     */
    public NodoBST getDerecho() {
        return derecho;
    }

    /**
     * Actualiza el hijo derecho.
     *
     * @param derecho nuevo hijo derecho
     * Complejidad temporal: O(1).
     */
    public void setDerecho(NodoBST derecho) {
        this.derecho = derecho;
    }
}
