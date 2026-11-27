package com.agroclima.estructuras;

import com.agroclima.excepciones.EstructuraVaciaException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Pila LIFO enlazada para conservar las lecturas satelitales más recientes.
 */
public class PilaAlertas {
    private NodoPila tope;
    private int tamanio;

    /**
     * Crea una pila vacía.
     *
     * Complejidad temporal: O(1).
     */
    public PilaAlertas() {
        tope = null;
        tamanio = 0;
    }

    /**
     * Inserta un registro en el tope de la pila.
     *
     * @param registro lectura que se almacenará
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(1).
     */
    public void push(RegistroClimatico registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        NodoPila nuevo = new NodoPila(registro);
        nuevo.setSiguiente(tope);
        tope = nuevo;
        tamanio++;
    }

    /**
     * Retira y devuelve el registro ubicado en el tope.
     *
     * @return registro retirado
     * @throws EstructuraVaciaException si la pila está vacía
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico pop() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No se puede retirar de una pila vacía.");
        }
        RegistroClimatico registro = tope.getDato();
        tope = tope.getSiguiente();
        tamanio--;
        return registro;
    }

    /**
     * Consulta el registro del tope sin retirarlo.
     *
     * @return registro ubicado en el tope
     * @throws EstructuraVaciaException si la pila está vacía
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico peek() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No se puede consultar el tope de una pila vacía.");
        }
        return tope.getDato();
    }

    /**
     * Indica si la pila no contiene registros.
     *
     * @return {@code true} cuando está vacía
     * Complejidad temporal: O(1).
     */
    public boolean isEmpty() {
        return tamanio == 0;
    }

    /**
     * Obtiene la cantidad de registros almacenados.
     *
     * @return número de elementos
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }

    /**
     * Copia hasta los últimos n registros desde el tope hacia abajo sin modificar la pila.
     *
     * @param n cantidad máxima de lecturas solicitadas
     * @return arreglo dimensionado al número de registros disponibles solicitados
     * @throws IllegalArgumentException si n es negativo
     * Complejidad temporal: O(k), donde k es el mínimo entre n y el tamaño de la pila.
     */
    public RegistroClimatico[] obtenerUltimasN(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("La cantidad solicitada no puede ser negativa.");
        }
        int cantidad = Math.min(n, tamanio);
        RegistroClimatico[] resultado = new RegistroClimatico[cantidad];
        NodoPila actual = tope;
        for (int indice = 0; indice < cantidad; indice++) {
            resultado[indice] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return resultado;
    }
}
