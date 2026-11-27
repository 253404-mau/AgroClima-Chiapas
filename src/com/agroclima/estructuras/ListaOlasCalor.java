package com.agroclima.estructuras;

import com.agroclima.excepciones.ElementoNoEncontradoException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Lista doblemente enlazada que registra observaciones asociadas a olas de calor.
 */
public class ListaOlasCalor {
    private NodoDoble cabeza;
    private NodoDoble cola;
    private int tamanio;

    /**
     * Crea una lista de olas de calor vacía.
     *
     * Complejidad temporal: O(1).
     */
    public ListaOlasCalor() {
        cabeza = null;
        cola = null;
        tamanio = 0;
    }

    /**
     * Inserta un registro al inicio de la lista.
     *
     * @param registro registro climático que se insertará
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(1).
     */
    public void insertarInicio(RegistroClimatico registro) {
        validarRegistro(registro);
        NodoDoble nuevo = new NodoDoble(registro);
        if (isEmpty()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setSiguiente(cabeza);
            cabeza.setAnterior(nuevo);
            cabeza = nuevo;
        }
        tamanio++;
    }

    /**
     * Inserta un registro al final de la lista.
     *
     * @param registro registro climático que se insertará
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(1).
     */
    public void insertarFinal(RegistroClimatico registro) {
        validarRegistro(registro);
        NodoDoble nuevo = new NodoDoble(registro);
        if (isEmpty()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.setAnterior(cola);
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamanio++;
    }

    /**
     * Agrega al final los registros cuya temperatura máxima alcanza el umbral indicado.
     *
     * @param registros registros del catálogo que se inspeccionarán
     * @param umbralTempMax temperatura máxima mínima, inclusive
     * @throws IllegalArgumentException si el arreglo es nulo o contiene registros nulos
     * Complejidad temporal: O(n), donde n es la longitud del arreglo.
     */
    public void cargarDesdeCatalogo(RegistroClimatico[] registros, double umbralTempMax) {
        if (registros == null) {
            throw new IllegalArgumentException("El arreglo de registros no puede ser nulo.");
        }
        for (RegistroClimatico registro : registros) {
            validarRegistro(registro);
            if (registro.getTempMax() >= umbralTempMax) {
                insertarFinal(registro);
            }
        }
    }

    /**
     * Elimina el primer registro que coincide con fecha y municipio.
     *
     * @param fecha fecha exacta que se buscará
     * @param municipio municipio exacto que se buscará
     * @throws ElementoNoEncontradoException si no existe una coincidencia
     * @throws IllegalArgumentException si fecha o municipio son nulos
     * Complejidad temporal: O(n), donde n es el tamaño de la lista.
     */
    public void eliminarPorFechaYMunicipio(String fecha, String municipio)
            throws ElementoNoEncontradoException {
        if (fecha == null || municipio == null) {
            throw new IllegalArgumentException("La fecha y el municipio no pueden ser nulos.");
        }
        NodoDoble actual = cabeza;
        while (actual != null
                && (!fecha.equals(actual.getDato().getFecha())
                || !municipio.equals(actual.getDato().getMunicipio()))) {
            actual = actual.getSiguiente();
        }
        if (actual == null) {
            throw new ElementoNoEncontradoException(
                    "No existe un registro para la fecha " + fecha + " y municipio " + municipio + ".");
        }

        NodoDoble anterior = actual.getAnterior();
        NodoDoble siguiente = actual.getSiguiente();
        if (anterior == null) {
            cabeza = siguiente;
        } else {
            anterior.setSiguiente(siguiente);
        }
        if (siguiente == null) {
            cola = anterior;
        } else {
            siguiente.setAnterior(anterior);
        }
        tamanio--;
    }

    /**
     * Devuelve una copia de los registros en orden desde la cabeza hasta la cola.
     *
     * @return arreglo de registros de adelante hacia atrás
     * Complejidad temporal: O(n), donde n es el tamaño de la lista.
     */
    public RegistroClimatico[] obtenerAdelante() {
        RegistroClimatico[] resultado = new RegistroClimatico[tamanio];
        NodoDoble actual = cabeza;
        for (int indice = 0; indice < tamanio; indice++) {
            resultado[indice] = actual.getDato();
            actual = actual.getSiguiente();
        }
        return resultado;
    }

    /**
     * Devuelve una copia de los registros en orden desde la cola hasta la cabeza.
     *
     * @return arreglo de registros de atrás hacia adelante
     * Complejidad temporal: O(n), donde n es el tamaño de la lista.
     */
    public RegistroClimatico[] obtenerAtras() {
        RegistroClimatico[] resultado = new RegistroClimatico[tamanio];
        NodoDoble actual = cola;
        for (int indice = 0; indice < tamanio; indice++) {
            resultado[indice] = actual.getDato();
            actual = actual.getAnterior();
        }
        return resultado;
    }

    /**
     * Indica si la lista no contiene registros.
     *
     * @return {@code true} cuando está vacía
     * Complejidad temporal: O(1).
     */
    public boolean isEmpty() {
        return tamanio == 0;
    }

    /**
     * Obtiene el número de registros almacenados.
     *
     * @return cantidad de nodos
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }

    /**
     * Verifica que el registro que se insertará no sea nulo.
     *
     * @param registro registro por validar
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(1).
     */
    private void validarRegistro(RegistroClimatico registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El registro climático no puede ser nulo.");
        }
    }
}
