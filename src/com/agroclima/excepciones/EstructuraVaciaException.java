package com.agroclima.excepciones;

/**
 * Indica que se intentó operar sobre una estructura de datos vacía.
 */
public class EstructuraVaciaException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje predeterminado.
     *
     * Complejidad temporal: O(1).
     */
    public EstructuraVaciaException() {
        super("La estructura de datos está vacía.");
    }

    /**
     * Crea la excepción con un mensaje específico.
     *
     * @param mensaje detalle del error
     * Complejidad temporal: O(1).
     */
    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción con un mensaje y su causa original.
     *
     * @param mensaje detalle del error
     * @param causa error que originó esta excepción
     * Complejidad temporal: O(1).
     */
    public EstructuraVaciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
