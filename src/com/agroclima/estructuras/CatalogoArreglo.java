package com.agroclima.estructuras;

import com.agroclima.excepciones.ElementoNoEncontradoException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Catálogo de registros climáticos almacenado en un arreglo contiguo de tamaño exacto.
 */
public class CatalogoArreglo {
    private RegistroClimatico[] registros;
    private boolean ordenadoPorFecha;

    /**
     * Crea un catálogo vacío.
     *
     * Complejidad temporal: O(1).
     */
    public CatalogoArreglo() {
        this.registros = new RegistroClimatico[0];
        this.ordenadoPorFecha = true;
    }

    /**
     * Inicializa el catálogo con una copia del arreglo recibido.
     *
     * @param registros registros climáticos iniciales
     * @throws IllegalArgumentException si el arreglo es nulo o contiene registros nulos
     * Complejidad temporal: O(n), donde n es el número de registros.
     */
    public CatalogoArreglo(RegistroClimatico[] registros) {
        validarRegistros(registros);
        this.registros = copiarRegistros(registros);
        this.ordenadoPorFecha = false;
    }

    /**
     * Agrega otro arreglo al catálogo preservando los registros ya cargados.
     *
     * @param nuevosRegistros registros que se anexarán
     * @throws IllegalArgumentException si el arreglo es nulo o contiene registros nulos
     * Complejidad temporal: O(n + m), donde n es el tamaño actual y m el tamaño agregado.
     */
    public void agregarRegistros(RegistroClimatico[] nuevosRegistros) {
        validarRegistros(nuevosRegistros);
        if (nuevosRegistros.length > Integer.MAX_VALUE - registros.length) {
            throw new IllegalArgumentException("La cantidad de registros excede el tamaño máximo del arreglo.");
        }
        RegistroClimatico[] combinados = new RegistroClimatico[registros.length + nuevosRegistros.length];
        copiarA(registros, combinados, 0);
        copiarA(nuevosRegistros, combinados, registros.length);
        registros = combinados;
        ordenadoPorFecha = false;
    }

    /**
     * Devuelve una copia independiente de los registros para mantener encapsulado el arreglo interno.
     *
     * @return copia de los registros almacenados
     * Complejidad temporal: O(n), donde n es el número de registros.
     */
    public RegistroClimatico[] obtenerRegistros() {
        return copiarRegistros(registros);
    }

    /**
     * Devuelve el número de registros almacenados.
     *
     * @return cantidad de registros
     * Complejidad temporal: O(1).
     */
    public int obtenerCantidad() {
        return registros.length;
    }

    /**
     * Ordena el catálogo de mayor a menor temperatura máxima mediante MergeSort.
     *
     * Complejidad temporal: O(n log n).
     * Complejidad espacial: O(n).
     */
    public void mergeSortPorTempMax() {
        if (registros.length > 1) {
            RegistroClimatico[] auxiliar = new RegistroClimatico[registros.length];
            mergeSortPorTempMax(0, registros.length - 1, auxiliar);
        }
        ordenadoPorFecha = false;
    }

    /**
     * Divide recursivamente el arreglo para ordenar sus segmentos por temperatura.
     *
     * @param inicio primer índice del segmento
     * @param fin último índice del segmento
     * @param auxiliar arreglo auxiliar reutilizado por la recursión
     * Complejidad temporal: O(n log n) para el segmento.
     */
    private void mergeSortPorTempMax(int inicio, int fin, RegistroClimatico[] auxiliar) {
        if (inicio >= fin) {
            return;
        }
        int medio = inicio + (fin - inicio) / 2;
        mergeSortPorTempMax(inicio, medio, auxiliar);
        mergeSortPorTempMax(medio + 1, fin, auxiliar);
        mezclarPorTempMax(inicio, medio, fin, auxiliar);
    }

    /**
     * Mezcla dos segmentos ordenados de mayor a menor temperatura máxima.
     *
     * @param inicio primer índice del segmento completo
     * @param medio último índice del segmento izquierdo
     * @param fin último índice del segmento derecho
     * @param auxiliar arreglo temporal
     * Complejidad temporal: O(k), donde k es el tamaño del segmento mezclado.
     */
    private void mezclarPorTempMax(int inicio, int medio, int fin, RegistroClimatico[] auxiliar) {
        int izquierda = inicio;
        int derecha = medio + 1;
        int destino = inicio;
        while (izquierda <= medio && derecha <= fin) {
            if (registros[izquierda].getTempMax() >= registros[derecha].getTempMax()) {
                auxiliar[destino++] = registros[izquierda++];
            } else {
                auxiliar[destino++] = registros[derecha++];
            }
        }
        while (izquierda <= medio) {
            auxiliar[destino++] = registros[izquierda++];
        }
        while (derecha <= fin) {
            auxiliar[destino++] = registros[derecha++];
        }
        for (int indice = inicio; indice <= fin; indice++) {
            registros[indice] = auxiliar[indice];
        }
    }

    /**
     * Ordena cronológicamente por fecha ISO mediante QuickSort.
     *
     * Complejidad temporal: O(n log n) en promedio y O(n²) en el peor caso.
     * Complejidad espacial: O(log n) promedio por la pila de recursión.
     */
    public void quickSortPorFecha() {
        if (registros.length > 1) {
            quickSortPorFecha(0, registros.length - 1);
        }
        ordenadoPorFecha = true;
    }

    /**
     * Ordena un segmento cronológicamente usando el pivote central.
     *
     * @param bajo primer índice del segmento
     * @param alto último índice del segmento
     * Complejidad temporal: O(k log k) promedio y O(k²) peor caso para k elementos.
     */
    private void quickSortPorFecha(int bajo, int alto) {
        int izquierda = bajo;
        int derecha = alto;
        String pivote = registros[bajo + (alto - bajo) / 2].getFecha();
        while (izquierda <= derecha) {
            while (registros[izquierda].getFecha().compareTo(pivote) < 0) {
                izquierda++;
            }
            while (registros[derecha].getFecha().compareTo(pivote) > 0) {
                derecha--;
            }
            if (izquierda <= derecha) {
                intercambiar(izquierda, derecha);
                izquierda++;
                derecha--;
            }
        }
        if (bajo < derecha) {
            quickSortPorFecha(bajo, derecha);
        }
        if (izquierda < alto) {
            quickSortPorFecha(izquierda, alto);
        }
    }

    /**
     * Busca una fecha exacta, ordenando el catálogo por fecha si aún no está ordenado.
     *
     * @param fecha fecha ISO YYYY-MM-DD
     * @return copia del registro encontrado
     * @throws ElementoNoEncontradoException si no hay registros con esa fecha
     * @throws IllegalArgumentException si la fecha es nula
     * Complejidad temporal: O(log n) si ya está ordenado; O(n log n) la primera búsqueda tras un cambio.
     */
    public RegistroClimatico busquedaBinariaPorFecha(String fecha)
            throws ElementoNoEncontradoException {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de búsqueda no puede ser nula.");
        }
        if (!ordenadoPorFecha) {
            quickSortPorFecha();
        }
        int bajo = 0;
        int alto = registros.length - 1;
        while (bajo <= alto) {
            int medio = bajo + (alto - bajo) / 2;
            int comparacion = registros[medio].getFecha().compareTo(fecha);
            if (comparacion == 0) {
                return copiarRegistro(registros[medio]);
            }
            if (comparacion < 0) {
                bajo = medio + 1;
            } else {
                alto = medio - 1;
            }
        }
        throw new ElementoNoEncontradoException("No existe un registro para la fecha " + fecha + ".");
    }

    /**
     * Devuelve un subarreglo con los registros cuya precipitación supera el umbral indicado.
     *
     * @param mm precipitación mínima exclusiva, en milímetros
     * @return arreglo dimensionado exactamente al número de coincidencias
     * Complejidad temporal: O(n).
     */
    public RegistroClimatico[] filtrarPorPrecipitacionMinima(double mm) {
        int coincidencias = 0;
        for (RegistroClimatico registro : registros) {
            if (registro.getPrecipitacion() > mm) {
                coincidencias++;
            }
        }
        RegistroClimatico[] resultado = new RegistroClimatico[coincidencias];
        int indiceResultado = 0;
        for (RegistroClimatico registro : registros) {
            if (registro.getPrecipitacion() > mm) {
                resultado[indiceResultado++] = copiarRegistro(registro);
            }
        }
        return resultado;
    }

    /**
     * Intercambia dos posiciones del arreglo.
     *
     * @param primero primer índice
     * @param segundo segundo índice
     * Complejidad temporal: O(1).
     */
    private void intercambiar(int primero, int segundo) {
        RegistroClimatico temporal = registros[primero];
        registros[primero] = registros[segundo];
        registros[segundo] = temporal;
    }

    /**
     * Valida que el arreglo y todos sus elementos sean válidos.
     *
     * @param arreglo registros por validar
     * @throws IllegalArgumentException si el arreglo o un registro es nulo
     * Complejidad temporal: O(n).
     */
    private void validarRegistros(RegistroClimatico[] arreglo) {
        if (arreglo == null) {
            throw new IllegalArgumentException("El arreglo de registros no puede ser nulo.");
        }
        for (RegistroClimatico registro : arreglo) {
            if (registro == null) {
                throw new IllegalArgumentException("El arreglo no puede contener registros nulos.");
            }
        }
    }

    /**
     * Copia todos los registros del origen al destino desde la posición indicada.
     *
     * @param origen arreglo origen
     * @param destino arreglo destino
     * @param inicioDestino posición inicial de escritura
     * Complejidad temporal: O(n), donde n es la longitud del origen.
     */
    private void copiarA(RegistroClimatico[] origen, RegistroClimatico[] destino, int inicioDestino) {
        for (int indice = 0; indice < origen.length; indice++) {
            destino[inicioDestino + indice] = copiarRegistro(origen[indice]);
        }
    }

    /**
     * Crea una copia independiente de un registro climático.
     *
     * @param registro registro origen
     * @return registro copiado
     * Complejidad temporal: O(1), sin considerar el tamaño de las cadenas.
     */
    private RegistroClimatico copiarRegistro(RegistroClimatico registro) {
        return new RegistroClimatico(registro.getFecha(), registro.getMunicipio(),
                registro.getTempMax(), registro.getTempMin(), registro.getPrecipitacion(),
                registro.getRadiacionSolar(), registro.getHumedad());
    }

    /**
     * Crea una copia independiente del arreglo y sus registros.
     *
     * @param origen arreglo que se copiará
     * @return copia profunda del arreglo
     * Complejidad temporal: O(n), donde n es el número de registros.
     */
    private RegistroClimatico[] copiarRegistros(RegistroClimatico[] origen) {
        RegistroClimatico[] copia = new RegistroClimatico[origen.length];
        copiarA(origen, copia, 0);
        return copia;
    }
}
