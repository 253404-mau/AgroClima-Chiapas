package com.agroclima.estructuras;

import com.agroclima.excepciones.EstructuraVaciaException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Max-Heap de emergencias climáticas ordenado por precipitación y temperatura máxima.
 */
public class ColaPrioridadEmergencias {
    private static final int CAPACIDAD_INICIAL = 10;

    private RegistroClimatico[] heap;
    private int tamanio;

    /**
     * Crea una cola de prioridad vacía.
     *
     * Complejidad temporal: O(1).
     */
    public ColaPrioridadEmergencias() {
        heap = new RegistroClimatico[CAPACIDAD_INICIAL];
        tamanio = 0;
    }

    /**
     * Inserta una emergencia y restablece la propiedad de Max-Heap.
     *
     * @param registro registro climático que representa la emergencia
     * @throws IllegalArgumentException si el registro es nulo
     * Complejidad temporal: O(log n) amortizada; redimensionar requiere O(n).
     */
    public void insertar(RegistroClimatico registro) {
        if (registro == null) {
            throw new IllegalArgumentException("El registro climático no puede ser nulo.");
        }
        if (tamanio == heap.length) {
            redimensionar();
        }
        heap[tamanio] = registro;
        heapifyUp(tamanio);
        tamanio++;
    }

    /**
     * Extrae y devuelve la emergencia de mayor prioridad.
     *
     * @return registro con la mayor precipitación y, en empate, mayor temperatura máxima
     * @throws EstructuraVaciaException si el montículo está vacío
     * Complejidad temporal: O(log n).
     */
    public RegistroClimatico extraerMaximo() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No se puede extraer de una cola de prioridad vacía.");
        }
        return extraerRaiz();
    }

    /**
     * Consulta la emergencia de mayor prioridad sin extraerla.
     *
     * @return registro en la raíz del montículo
     * @throws EstructuraVaciaException si el montículo está vacío
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico verMaximo() throws EstructuraVaciaException {
        if (isEmpty()) {
            throw new EstructuraVaciaException("No hay emergencias en la cola de prioridad.");
        }
        return heap[0];
    }

    /**
     * Obtiene los n eventos de mayor prioridad sin modificar el montículo original.
     *
     * @param n cantidad máxima de eventos solicitados
     * @return arreglo de registros en orden de extracción
     * @throws IllegalArgumentException si n es negativo
     * Complejidad temporal: O(n + k log n), donde k es el mínimo entre n y el tamaño del montículo.
     * Complejidad espacial: O(n + k).
     */
    public RegistroClimatico[] obtenerTopN(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("La cantidad solicitada no puede ser negativa.");
        }
        int cantidad = Math.min(n, tamanio);
        RegistroClimatico[] resultado = new RegistroClimatico[cantidad];
        RegistroClimatico[] copia = new RegistroClimatico[Math.max(CAPACIDAD_INICIAL, tamanio)];
        for (int indice = 0; indice < tamanio; indice++) {
            copia[indice] = heap[indice];
        }
        ColaPrioridadEmergencias temporal = new ColaPrioridadEmergencias();
        temporal.heap = copia;
        temporal.tamanio = tamanio;
        for (int indice = 0; indice < cantidad; indice++) {
            resultado[indice] = temporal.extraerRaiz();
        }
        return resultado;
    }

    /**
     * Indica si el montículo está vacío.
     *
     * @return {@code true} si no contiene emergencias
     * Complejidad temporal: O(1).
     */
    public boolean isEmpty() {
        return tamanio == 0;
    }

    /**
     * Obtiene el número de emergencias almacenadas.
     *
     * @return cantidad de registros
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }

    /**
     * Duplica la capacidad del arreglo del montículo.
     *
     * @throws IllegalStateException si se alcanza la capacidad máxima de un arreglo Java
     * Complejidad temporal: O(n), donde n es el tamaño actual del montículo.
     */
    private void redimensionar() {
        if (heap.length >= Integer.MAX_VALUE - 8) {
            throw new IllegalStateException("El montículo alcanzó la capacidad máxima de un arreglo.");
        }
        int nuevaCapacidad = heap.length > (Integer.MAX_VALUE - 8) / 2
                ? Integer.MAX_VALUE - 8 : heap.length * 2;
        RegistroClimatico[] nuevoHeap = new RegistroClimatico[nuevaCapacidad];
        for (int indice = 0; indice < tamanio; indice++) {
            nuevoHeap[indice] = heap[indice];
        }
        heap = nuevoHeap;
    }

    /**
     * Sube un nodo hasta recuperar la propiedad de Max-Heap.
     *
     * @param indice posición inicial
     * Complejidad temporal: O(log n).
     */
    private void heapifyUp(int indice) {
        int actual = indice;
        while (actual > 0) {
            int padre = (actual - 1) / 2;
            if (comparar(heap[actual], heap[padre]) <= 0) {
                break;
            }
            intercambiar(actual, padre);
            actual = padre;
        }
    }

    /**
     * Baja un nodo hasta recuperar la propiedad de Max-Heap.
     *
     * @param indice posición inicial
     * Complejidad temporal: O(log n).
     */
    private void heapifyDown(int indice) {
        int actual = indice;
        while (true) {
            if (actual > (tamanio - 2) / 2) {
                return;
            }
            int hijoIzquierdo = actual * 2 + 1;
            int hijoDerecho = hijoIzquierdo + 1;
            int mayor = actual;
            if (hijoIzquierdo < tamanio && comparar(heap[hijoIzquierdo], heap[mayor]) > 0) {
                mayor = hijoIzquierdo;
            }
            if (hijoDerecho < tamanio && comparar(heap[hijoDerecho], heap[mayor]) > 0) {
                mayor = hijoDerecho;
            }
            if (mayor == actual) {
                return;
            }
            intercambiar(actual, mayor);
            actual = mayor;
        }
    }

    /**
     * Compara dos registros por precipitación y después por temperatura máxima.
     *
     * @param primero primer registro
     * @param segundo segundo registro
     * @return valor positivo si el primero tiene mayor prioridad, negativo si tiene menor y cero si empatan
     * Complejidad temporal: O(1).
     */
    private int comparar(RegistroClimatico primero, RegistroClimatico segundo) {
        int comparacionPrecipitacion = Double.compare(
                primero.getPrecipitacion(), segundo.getPrecipitacion());
        if (comparacionPrecipitacion != 0) {
            return comparacionPrecipitacion;
        }
        return Double.compare(primero.getTempMax(), segundo.getTempMax());
    }

    /**
     * Intercambia dos elementos del arreglo del montículo.
     *
     * @param primero primer índice
     * @param segundo segundo índice
     * Complejidad temporal: O(1).
     */
    private void intercambiar(int primero, int segundo) {
        RegistroClimatico temporal = heap[primero];
        heap[primero] = heap[segundo];
        heap[segundo] = temporal;
    }

    /**
     * Extrae la raíz, suponiendo que el montículo no está vacío.
     *
     * @return elemento extraído
     * Complejidad temporal: O(log n).
     */
    private RegistroClimatico extraerRaiz() {
        RegistroClimatico maximo = heap[0];
        tamanio--;
        if (tamanio == 0) {
            heap[0] = null;
        } else {
            heap[0] = heap[tamanio];
            heap[tamanio] = null;
            heapifyDown(0);
        }
        return maximo;
    }
}
