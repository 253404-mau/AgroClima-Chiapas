package com.agroclima.estructuras;

import com.agroclima.excepciones.ElementoNoEncontradoException;
import com.agroclima.modelos.RegistroClimatico;

/**
 * Tabla hash con encadenamiento separado para indexar registros por municipio o periodo.
 */
public class TablaHashMunicipios {
    private static final int CAPACIDAD_INICIAL = 17;

    private EntradaHash[] cubetas;
    private int tamanio;
    private long colisionesRegistradas;

    /**
     * Crea una tabla hash vacía con capacidad inicial prima.
     *
     * Complejidad temporal: O(1).
     */
    public TablaHashMunicipios() {
        cubetas = new EntradaHash[CAPACIDAD_INICIAL];
        tamanio = 0;
        colisionesRegistradas = 0;
    }

    /**
     * Calcula el índice de una clave con una función polinómica basada en 31.
     *
     * @param clave clave que se desea indexar
     * @return índice de cubeta dentro de la capacidad actual
     * @throws IllegalArgumentException si la clave es nula o vacía
     * Complejidad temporal: O(k), donde k es la longitud de la clave.
     */
    public int funcionHash(String clave) {
        String normalizada = normalizarClave(clave);
        long hash = 0;
        for (int indice = 0; indice < normalizada.length(); indice++) {
            hash = (hash * 31 + normalizada.charAt(indice)) % cubetas.length;
        }
        return (int) Math.abs(hash);
    }

    /**
     * Agrega un registro a la clave normalizada, creando una entrada si es necesario.
     *
     * @param clave municipio o periodo que indexa el registro
     * @param registro registro climático por agregar
     * @throws IllegalArgumentException si la clave es inválida o el registro es nulo
     * Complejidad temporal: O(k + r) en promedio O(k), amortizada por rehash; r es la longitud de la cubeta.
     */
    public void put(String clave, RegistroClimatico registro) {
        String normalizada = normalizarClave(clave);
        if (registro == null) {
            throw new IllegalArgumentException("El registro climático no puede ser nulo.");
        }
        int indice = funcionHash(normalizada);
        EntradaHash actual = cubetas[indice];
        while (actual != null) {
            if (actual.getClave().equals(normalizada)) {
                actual.agregarRegistro(registro);
                return;
            }
            actual = actual.getSiguiente();
        }
        if (cubetas[indice] != null) {
            colisionesRegistradas++;
        }
        EntradaHash nueva = new EntradaHash(normalizada, registro);
        nueva.setSiguiente(cubetas[indice]);
        cubetas[indice] = nueva;
        tamanio++;
        if (tamanio / (double) cubetas.length > 0.75) {
            rehash();
        }
    }

    /**
     * Recupera todos los registros asociados a una clave normalizada.
     *
     * @param clave clave de municipio o periodo
     * @return arreglo estático de registros en orden de inserción
     * @throws ElementoNoEncontradoException si la clave no está almacenada
     * @throws IllegalArgumentException si la clave es nula o vacía
     * Complejidad temporal: O(k + r + d), O(1) esperada para buscar la clave más el
     * costo de copiar los r registros asociados; d es la longitud de la cadena de colisiones.
     */
    public RegistroClimatico[] get(String clave) throws ElementoNoEncontradoException {
        String normalizada = normalizarClave(clave);
        int indice = funcionHash(normalizada);
        EntradaHash actual = cubetas[indice];
        while (actual != null && !actual.getClave().equals(normalizada)) {
            actual = actual.getSiguiente();
        }
        if (actual == null) {
            throw new ElementoNoEncontradoException("No existe la clave " + normalizada + " en la tabla hash.");
        }
        return actual.obtenerRegistros();
    }

    /**
     * Elimina la entrada completa para la clave indicada.
     *
     * @param clave clave de municipio o periodo
     * @return {@code true} si se eliminó una entrada; {@code false} si no existía
     * @throws IllegalArgumentException si la clave es nula o vacía
     * Complejidad temporal: O(k + d), donde d es la longitud de la cadena de colisiones.
     */
    public boolean remove(String clave) {
        String normalizada = normalizarClave(clave);
        int indice = funcionHash(normalizada);
        EntradaHash actual = cubetas[indice];
        EntradaHash anterior = null;
        while (actual != null && !actual.getClave().equals(normalizada)) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        if (actual == null) {
            return false;
        }
        if (anterior == null) {
            cubetas[indice] = actual.getSiguiente();
        } else {
            anterior.setSiguiente(actual.getSiguiente());
        }
        tamanio--;
        return true;
    }

    /**
     * Resume la capacidad, claves únicas, factor de carga y colisiones registradas.
     *
     * @return texto con estadísticas actuales de la tabla
     * Complejidad temporal: O(1).
     */
    public String obtenerEstadisticasHash() {
        double factorCarga = tamanio / (double) cubetas.length;
        return "Capacidad: " + cubetas.length
                + ", claves únicas: " + tamanio
                + ", factor de carga: " + factorCarga
                + ", colisiones registradas: " + colisionesRegistradas;
    }

    /**
     * Obtiene la cantidad de claves únicas almacenadas.
     *
     * @return número de entradas
     * Complejidad temporal: O(1).
     */
    public int size() {
        return tamanio;
    }

    /**
     * Obtiene la capacidad actual de la tabla.
     *
     * @return cantidad de cubetas
     * Complejidad temporal: O(1).
     */
    public int capacidad() {
        return cubetas.length;
    }

    /**
     * Normaliza una clave eliminando espacios en los extremos y pasando caracteres a minúsculas.
     *
     * @param clave clave original
     * @return clave normalizada
     * @throws IllegalArgumentException si la clave es nula o queda vacía
     * Complejidad temporal: O(k), donde k es la longitud de la clave.
     */
    private String normalizarClave(String clave) {
        if (clave == null) {
            throw new IllegalArgumentException("La clave no puede ser nula.");
        }
        String limpia = clave.trim();
        if (limpia.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede estar vacía.");
        }
        StringBuilder normalizada = new StringBuilder(limpia.length());
        for (int indice = 0; indice < limpia.length(); indice++) {
            normalizada.append(Character.toLowerCase(limpia.charAt(indice)));
        }
        return normalizada.toString();
    }

    /**
     * Redimensiona la tabla y redistribuye sus entradas al siguiente tamaño primo.
     *
     * @throws IllegalStateException si no puede ampliarse la capacidad
     * Complejidad temporal: O(n + p), donde n es el número de claves y p el costo de buscar el primo siguiente.
     */
    private void rehash() {
        if (cubetas.length > (Integer.MAX_VALUE - 2) / 2) {
            throw new IllegalStateException("La tabla hash alcanzó la capacidad máxima.");
        }
        int nuevaCapacidad = siguientePrimo(cubetas.length * 2 + 1);
        EntradaHash[] nuevasCubetas = new EntradaHash[nuevaCapacidad];
        for (EntradaHash cabeza : cubetas) {
            EntradaHash actual = cabeza;
            while (actual != null) {
                EntradaHash siguiente = actual.getSiguiente();
                int indice = funcionHashPara(actual.getClave(), nuevaCapacidad);
                actual.setSiguiente(nuevasCubetas[indice]);
                nuevasCubetas[indice] = actual;
                actual = siguiente;
            }
        }
        cubetas = nuevasCubetas;
    }

    /**
     * Calcula el hash polinómico para una capacidad indicada.
     *
     * @param clave clave ya normalizada
     * @param capacidad tamaño destino
     * @return índice de cubeta
     * Complejidad temporal: O(k), donde k es la longitud de la clave.
     */
    private int funcionHashPara(String clave, int capacidad) {
        long hash = 0;
        for (int indice = 0; indice < clave.length(); indice++) {
            hash = (hash * 31 + clave.charAt(indice)) % capacidad;
        }
        return (int) Math.abs(hash);
    }

    /**
     * Encuentra el primer entero primo mayor o igual al valor dado.
     *
     * @param candidato entero inicial
     * @return siguiente número primo
     * @throws IllegalStateException si se agota el rango de enteros
     * Complejidad temporal: O(sqrt(p) * q), donde p es el primo encontrado y q los candidatos probados.
     */
    private int siguientePrimo(int candidato) {
        int actual = Math.max(2, candidato);
        while (!esPrimo(actual)) {
            if (actual >= Integer.MAX_VALUE - 2) {
                throw new IllegalStateException("No se pudo encontrar una capacidad prima mayor.");
            }
            actual += actual == 2 ? 1 : 2;
        }
        return actual;
    }

    /**
     * Comprueba si un entero es primo por división de prueba.
     *
     * @param numero número por comprobar
     * @return {@code true} si es primo
     * Complejidad temporal: O(sqrt(numero)).
     */
    private boolean esPrimo(int numero) {
        if (numero < 2) {
            return false;
        }
        if (numero % 2 == 0) {
            return numero == 2;
        }
        for (int divisor = 3; divisor <= numero / divisor; divisor += 2) {
            if (numero % divisor == 0) {
                return false;
            }
        }
        return true;
    }
}
