package com.agroclima.estructuras;

import com.agroclima.modelos.RegistroClimatico;

/**
 * Entrada de una cubeta hash que conserva todos los registros de una clave.
 */
public class EntradaHash {
    private final String clave;
    private NodoRegistro cabeza;
    private NodoRegistro cola;
    private int cantidadRegistros;
    private EntradaHash siguiente;

    /**
     * Crea una entrada asociada a una clave y agrega su primer registro.
     *
     * @param clave clave normalizada del municipio o periodo
     * @param registro primer registro de la clave
     * @throws IllegalArgumentException si la clave está vacía o el registro es nulo
     * Complejidad temporal: O(k), donde k es la longitud de la clave.
     */
    public EntradaHash(String clave, RegistroClimatico registro) {
        if (clave == null || clave.isEmpty() || registro == null) {
            throw new IllegalArgumentException("La clave y el registro deben ser válidos.");
        }
        this.clave = clave;
        cabeza = new NodoRegistro(registro);
        cola = cabeza;
        cantidadRegistros = 1;
    }

    /**
     * Obtiene la clave de esta entrada.
     *
     * @return clave normalizada
     * Complejidad temporal: O(1).
     */
    public String getClave() {
        return clave;
    }

    /**
     * Obtiene la siguiente entrada de la cadena de colisiones.
     *
     * @return entrada siguiente o {@code null}
     * Complejidad temporal: O(1).
     */
    public EntradaHash getSiguiente() {
        return siguiente;
    }

    /**
     * Actualiza el enlace a la siguiente entrada de la cubeta.
     *
     * @param siguiente nueva entrada siguiente
     * Complejidad temporal: O(1).
     */
    public void setSiguiente(EntradaHash siguiente) {
        this.siguiente = siguiente;
    }

    /**
     * Agrega al final de la lista enlazada propia un registro climático.
     *
     * @param registro registro por agregar
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(1).
     */
    public void agregarRegistro(RegistroClimatico registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        NodoRegistro nuevo = new NodoRegistro(registro);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        cantidadRegistros++;
    }

    /**
     * Devuelve los registros asociados a esta clave en orden de inserción.
     *
     * @return arreglo estático de registros
     * Complejidad temporal: O(r), donde r es la cantidad de registros de esta entrada.
     */
    public RegistroClimatico[] obtenerRegistros() {
        RegistroClimatico[] resultado = new RegistroClimatico[cantidadRegistros];
        NodoRegistro actual = cabeza;
        for (int indice = 0; indice < cantidadRegistros; indice++) {
            resultado[indice] = actual.dato;
            actual = actual.siguiente;
        }
        return resultado;
    }

    /**
     * Nodo privado que enlaza los registros asociados a una clave hash.
     */
    private static final class NodoRegistro {
        private final RegistroClimatico dato;
        private NodoRegistro siguiente;

        /**
         * Crea un nodo de registro.
         *
         * @param dato registro climático
         * Complejidad temporal: O(1).
         */
        private NodoRegistro(RegistroClimatico dato) {
            this.dato = dato;
        }
    }
}
