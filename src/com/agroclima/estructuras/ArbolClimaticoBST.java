package com.agroclima.estructuras;

import com.agroclima.excepciones.ElementoNoEncontradoException;
import com.agroclima.excepciones.EstructuraVaciaException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Árbol binario de búsqueda ordenado por radiación solar y fecha.
 */
public class ArbolClimaticoBST {
    private NodoBST raiz;
    private int tamanio;

    /**
     * Crea un árbol climático vacío.
     *
     * Complejidad temporal: O(1).
     */
    public ArbolClimaticoBST() {
        raiz = null;
        tamanio = 0;
    }

    /**
     * Inserta un registro, conservando duplicados de radiación mediante el desempate por fecha.
     *
     * @param registro registro climático que se insertará
     * @throws IllegalArgumentException si el registro, la fecha o sus valores clave no son válidos
     * Complejidad temporal: O(log n) promedio y O(n) en el peor caso.
     */
    public void insertar(RegistroClimatico registro) {
        validarRegistro(registro);
        raiz = insertar(raiz, registro);
        tamanio++;
    }

    /**
     * Busca un registro cuya radiación solar coincida exactamente.
     *
     * @param radiacion radiación solar buscada
     * @return registro coincidente
     * @throws ElementoNoEncontradoException si no hay registros con esa radiación
     * @throws IllegalArgumentException si la radiación no es finita
     * Complejidad temporal: O(log n) promedio y O(n) en el peor caso.
     */
    public RegistroClimatico buscarPorRadiacion(double radiacion)
            throws ElementoNoEncontradoException {
        validarRadiacion(radiacion);
        NodoBST actual = raiz;
        while (actual != null) {
            int comparacion = Double.compare(radiacion, actual.getDato().getRadiacionSolar());
            if (comparacion == 0) {
                return actual.getDato();
            }
            actual = comparacion < 0 ? actual.getIzquierdo() : actual.getDerecho();
        }
        throw new ElementoNoEncontradoException(
                "No existe un registro con radiación solar " + radiacion + ".");
    }

    /**
     * Elimina el nodo que coincide con radiación solar y fecha.
     *
     * @param radiacion radiación solar del registro
     * @param fecha fecha del registro
     * @throws ElementoNoEncontradoException si no existe el registro indicado
     * @throws IllegalArgumentException si la radiación no es finita o la fecha es nula
     * Complejidad temporal: O(log n) promedio y O(n) en el peor caso.
     */
    public void eliminar(double radiacion, String fecha) throws ElementoNoEncontradoException {
        validarRadiacion(radiacion);
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        if (!contiene(raiz, radiacion, fecha)) {
            throw new ElementoNoEncontradoException(
                    "No existe un registro con radiación " + radiacion + " y fecha " + fecha + ".");
        }
        raiz = eliminar(raiz, radiacion, fecha);
        tamanio--;
    }

    /**
     * Devuelve todos los registros en orden ascendente de radiación y fecha.
     *
     * @return arreglo con el recorrido In-Order
     * Complejidad temporal: O(n).
     */
    public RegistroClimatico[] recorridoInOrder() {
        RegistroClimatico[] resultado = new RegistroClimatico[tamanio];
        llenarInOrder(raiz, resultado, new int[1]);
        return resultado;
    }

    /**
     * Devuelve todos los registros en recorrido Pre-Order.
     *
     * @return arreglo con el recorrido Pre-Order
     * Complejidad temporal: O(n).
     */
    public RegistroClimatico[] recorridoPreOrder() {
        RegistroClimatico[] resultado = new RegistroClimatico[tamanio];
        llenarPreOrder(raiz, resultado, new int[1]);
        return resultado;
    }

    /**
     * Calcula el promedio general de radiación mediante acumulación Post-Order.
     *
     * @return promedio de radiación solar almacenada
     * @throws EstructuraVaciaException si el árbol no contiene registros
     * Complejidad temporal: O(n).
     */
    public double calcularPromedioPostOrder() throws EstructuraVaciaException {
        if (raiz == null) {
            throw new EstructuraVaciaException("No se puede calcular el promedio de un árbol vacío.");
        }
        double[] suma = new double[1];
        int[] cantidad = new int[1];
        acumularPostOrder(raiz, suma, cantidad);
        return suma[0] / cantidad[0];
    }

    /**
     * Devuelve los registros que pertenecen al municipio indicado.
     *
     * @param municipio municipio que se desea filtrar
     * @return arreglo dimensionado exactamente al número de coincidencias
     * @throws IllegalArgumentException si el municipio es nulo
     * Complejidad temporal: O(n).
     */
    public RegistroClimatico[] filtrarRamaPorMunicipio(String municipio) {
        if (municipio == null) {
            throw new IllegalArgumentException("El municipio no puede ser nulo.");
        }
        int cantidad = contarMunicipio(raiz, municipio);
        RegistroClimatico[] resultado = new RegistroClimatico[cantidad];
        llenarMunicipio(raiz, municipio, resultado, new int[1]);
        return resultado;
    }

    /**
     * Obtiene la cantidad de nodos del árbol.
     *
     * @return número de registros
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }

    /**
     * Indica si el árbol no contiene registros.
     *
     * @return {@code true} si el árbol está vacío
     * Complejidad temporal: O(1).
     */
    public boolean isEmpty() {
        return raiz == null;
    }

    /**
     * Inserta recursivamente un registro según el comparador del árbol.
     *
     * @param actual raíz del subárbol inspeccionado
     * @param registro registro por insertar
     * @return raíz del subárbol actualizado
     * Complejidad temporal: O(h), donde h es la altura del subárbol.
     */
    private NodoBST insertar(NodoBST actual, RegistroClimatico registro) {
        if (actual == null) {
            return new NodoBST(registro);
        }
        if (comparar(registro, actual.getDato()) < 0) {
            actual.setIzquierdo(insertar(actual.getIzquierdo(), registro));
        } else {
            actual.setDerecho(insertar(actual.getDerecho(), registro));
        }
        return actual;
    }

    /**
     * Comprueba si una clave radiación-fecha está presente en el subárbol.
     *
     * @param actual raíz del subárbol inspeccionado
     * @param radiacion clave de radiación
     * @param fecha clave de fecha
     * @return {@code true} si se encuentra la clave
     * Complejidad temporal: O(h), donde h es la altura del subárbol.
     */
    private boolean contiene(NodoBST actual, double radiacion, String fecha) {
        while (actual != null) {
            int comparacion = compararClave(radiacion, fecha, actual.getDato());
            if (comparacion == 0) {
                return true;
            }
            actual = comparacion < 0 ? actual.getIzquierdo() : actual.getDerecho();
        }
        return false;
    }

    /**
     * Elimina una clave del subárbol y sustituye nodos de dos hijos por su sucesor In-Order.
     *
     * @param actual raíz del subárbol inspeccionado
     * @param radiacion clave de radiación
     * @param fecha clave de fecha
     * @return raíz del subárbol resultante
     * Complejidad temporal: O(h), donde h es la altura del subárbol.
     */
    private NodoBST eliminar(NodoBST actual, double radiacion, String fecha) {
        int comparacion = compararClave(radiacion, fecha, actual.getDato());
        if (comparacion < 0) {
            actual.setIzquierdo(eliminar(actual.getIzquierdo(), radiacion, fecha));
        } else if (comparacion > 0) {
            actual.setDerecho(eliminar(actual.getDerecho(), radiacion, fecha));
        } else if (actual.getIzquierdo() == null) {
            return actual.getDerecho();
        } else if (actual.getDerecho() == null) {
            return actual.getIzquierdo();
        } else {
            NodoBST sucesor = minimo(actual.getDerecho());
            actual.setDato(sucesor.getDato());
            actual.setDerecho(eliminar(actual.getDerecho(),
                    sucesor.getDato().getRadiacionSolar(), sucesor.getDato().getFecha()));
        }
        return actual;
    }

    /**
     * Localiza el nodo de menor clave en un subárbol.
     *
     * @param actual raíz de un subárbol no vacío
     * @return nodo mínimo
     * Complejidad temporal: O(h), donde h es la altura del subárbol.
     */
    private NodoBST minimo(NodoBST actual) {
        NodoBST minimo = actual;
        while (minimo.getIzquierdo() != null) {
            minimo = minimo.getIzquierdo();
        }
        return minimo;
    }

    /**
     * Recorre el árbol In-Order y copia sus registros al arreglo destino.
     *
     * @param actual raíz del subárbol
     * @param resultado arreglo de salida
     * @param indice posición de escritura mutable
     * Complejidad temporal: O(k), donde k es el número de nodos del subárbol.
     */
    private void llenarInOrder(NodoBST actual, RegistroClimatico[] resultado, int[] indice) {
        if (actual == null) {
            return;
        }
        llenarInOrder(actual.getIzquierdo(), resultado, indice);
        resultado[indice[0]++] = actual.getDato();
        llenarInOrder(actual.getDerecho(), resultado, indice);
    }

    /**
     * Recorre el árbol Pre-Order y copia sus registros al arreglo destino.
     *
     * @param actual raíz del subárbol
     * @param resultado arreglo de salida
     * @param indice posición de escritura mutable
     * Complejidad temporal: O(k), donde k es el número de nodos del subárbol.
     */
    private void llenarPreOrder(NodoBST actual, RegistroClimatico[] resultado, int[] indice) {
        if (actual == null) {
            return;
        }
        resultado[indice[0]++] = actual.getDato();
        llenarPreOrder(actual.getIzquierdo(), resultado, indice);
        llenarPreOrder(actual.getDerecho(), resultado, indice);
    }

    /**
     * Acumula radiaciones y cantidad visitando hijos antes que el nodo actual.
     *
     * @param actual raíz del subárbol
     * @param suma acumulador de radiación
     * @param cantidad contador de nodos
     * Complejidad temporal: O(k), donde k es el número de nodos del subárbol.
     */
    private void acumularPostOrder(NodoBST actual, double[] suma, int[] cantidad) {
        if (actual == null) {
            return;
        }
        acumularPostOrder(actual.getIzquierdo(), suma, cantidad);
        acumularPostOrder(actual.getDerecho(), suma, cantidad);
        suma[0] += actual.getDato().getRadiacionSolar();
        cantidad[0]++;
    }

    /**
     * Cuenta los nodos cuyo municipio coincide con el solicitado.
     *
     * @param actual raíz del subárbol
     * @param municipio municipio buscado
     * @return cantidad de coincidencias
     * Complejidad temporal: O(k), donde k es el número de nodos del subárbol.
     */
    private int contarMunicipio(NodoBST actual, String municipio) {
        if (actual == null) {
            return 0;
        }
        int coincide = municipio.equals(actual.getDato().getMunicipio()) ? 1 : 0;
        return coincide + contarMunicipio(actual.getIzquierdo(), municipio)
                + contarMunicipio(actual.getDerecho(), municipio);
    }

    /**
     * Recorre el árbol y copia los nodos del municipio solicitado.
     *
     * @param actual raíz del subárbol
     * @param municipio municipio buscado
     * @param resultado arreglo de salida
     * @param indice posición de escritura mutable
     * Complejidad temporal: O(k), donde k es el número de nodos del subárbol.
     */
    private void llenarMunicipio(NodoBST actual, String municipio,
                                 RegistroClimatico[] resultado, int[] indice) {
        if (actual == null) {
            return;
        }
        if (municipio.equals(actual.getDato().getMunicipio())) {
            resultado[indice[0]++] = actual.getDato();
        }
        llenarMunicipio(actual.getIzquierdo(), municipio, resultado, indice);
        llenarMunicipio(actual.getDerecho(), municipio, resultado, indice);
    }

    /**
     * Compara dos claves usando radiación solar y fecha como desempate.
     *
     * @param primero primer registro
     * @param segundo segundo registro
     * @return resultado lexicográfico de las claves
     * Complejidad temporal: O(f), donde f es el tamaño de las fechas empatadas.
     */
    private int comparar(RegistroClimatico primero, RegistroClimatico segundo) {
        int comparacionRadiacion = Double.compare(
                primero.getRadiacionSolar(), segundo.getRadiacionSolar());
        return comparacionRadiacion != 0
                ? comparacionRadiacion : primero.getFecha().compareTo(segundo.getFecha());
    }

    /**
     * Compara una clave radiación-fecha con la clave de un registro.
     *
     * @param radiacion radiación buscada
     * @param fecha fecha buscada
     * @param registro registro de referencia
     * @return resultado lexicográfico de las claves
     * Complejidad temporal: O(f), donde f es la longitud de las fechas comparadas.
     */
    private int compararClave(double radiacion, String fecha, RegistroClimatico registro) {
        int comparacionRadiacion = Double.compare(radiacion, registro.getRadiacionSolar());
        return comparacionRadiacion != 0
                ? comparacionRadiacion : fecha.compareTo(registro.getFecha());
    }

    /**
     * Valida que el registro y sus campos de ordenamiento sean utilizables.
     *
     * @param registro registro por validar
     * @throws IllegalArgumentException si el registro, fecha o radiación son inválidos
     * Complejidad temporal: O(1).
     */
    private void validarRegistro(RegistroClimatico registro) {
        if (registro == null || registro.getFecha() == null) {
            throw new IllegalArgumentException("El registro y su fecha no pueden ser nulos.");
        }
        validarRadiacion(registro.getRadiacionSolar());
    }

    /**
     * Valida que la radiación sea un valor finito.
     *
     * @param radiacion radiación por validar
     * @throws IllegalArgumentException si el valor no es finito
     * Complejidad temporal: O(1).
     */
    private void validarRadiacion(double radiacion) {
        if (!Double.isFinite(radiacion)) {
            throw new IllegalArgumentException("La radiación debe ser un valor finito.");
        }
    }
}
