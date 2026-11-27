package com.agroclima.excepciones;

/**
 * Indica que no se encontró el elemento solicitado en una estructura.
 */
public class ElementoNoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje predeterminado.
     *
     * Complejidad temporal: O(1).
     */
    public ElementoNoEncontradoException() {
        super("No se encontró el elemento solicitado.");
    }

    /**
     * Crea la excepción con un mensaje específico.
     *
     * @param mensaje detalle del error
     * Complejidad temporal: O(1).
     */
    public ElementoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción con un mensaje y su causa original.
     *
     * @param mensaje detalle del error
     * @param causa error que originó esta excepción
     * Complejidad temporal: O(1).
     */
    public ElementoNoEncontradoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
