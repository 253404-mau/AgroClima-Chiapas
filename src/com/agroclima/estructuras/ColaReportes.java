package com.agroclima.estructuras;

import com.agroclima.excepciones.EstructuraVaciaException;
import com.agroclima.modelos.ReporteAgricola;

/**
 * Cola FIFO enlazada para procesar reportes agrícolas en orden de llegada.
 */
public class ColaReportes {
    private NodoCola frente;
    private NodoCola fin;
    private int tamanio;

    /**
     * Crea una cola de reportes vacía.
     *
     * Complejidad temporal: O(1).
     */
    public ColaReportes() {
        frente = null;
        fin = null;
        tamanio = 0;
    }

    /**
     * Agrega un reporte al final de la cola.
     *
     * @param reporte reporte agrícola que se agregará
     * @throws IllegalArgumentException si el reporte es nulo
     * Complejidad temporal: O(1).
     */
    public void enqueue(ReporteAgricola reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("El reporte no puede ser nulo.");
        }
        NodoCola nuevo = new NodoCola(reporte);
        if (isEmpty()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamanio++;
    }

    /**
     * Retira y devuelve el reporte del frente de la cola.
     *
     * @return reporte retirado
     * @throws EstructuraVaciaException si la cola está vacía
     * Complejidad temporal: O(1).
     */
    public ReporteAgricola dequeue() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No se puede desencolar de una cola vacía.");
        }
        ReporteAgricola reporte = frente.getDato();
        frente = frente.getSiguiente();
        tamanio--;
        if (frente == null) {
            fin = null;
        }
        return reporte;
    }

    /**
     * Consulta el reporte del frente sin retirarlo.
     *
     * @return reporte ubicado al frente
     * @throws EstructuraVaciaException si la cola está vacía
     * Complejidad temporal: O(1).
     */
    public ReporteAgricola front() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No se puede consultar el frente de una cola vacía.");
        }
        return frente.getDato();
    }

    /**
     * Copia todos los reportes desde el frente hasta el fin sin modificar la cola.
     *
     * @return arreglo de reportes en orden FIFO
     * Complejidad temporal: O(n), donde n es el tamaño de la cola.
     */
    public ReporteAgricola[] obtenerTodos() {
        ReporteAgricola[] resultado = new ReporteAgricola[tamanio];
        NodoCola actual = frente;
        for (int indice = 0; indice < tamanio; indice++) {
            resultado[indice] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return resultado;
    }

    /**
     * Indica si la cola no contiene reportes.
     *
     * @return {@code true} cuando está vacía
     * Complejidad temporal: O(1).
     */
    public boolean isEmpty() {
        return tamanio == 0;
    }

    /**
     * Obtiene el número de reportes almacenados.
     *
     * @return cantidad de elementos
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }
}
