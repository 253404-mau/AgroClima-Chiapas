package com.agroclima.excepciones;

/**
 * Indica que un archivo o registro CSV no cumple con el formato esperado.
 */
public class FormatoCSVInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con un mensaje predeterminado.
     *
     * Complejidad temporal: O(1).
     */
    public FormatoCSVInvalidoException() {
        super("El formato del archivo CSV es inválido.");
    }

    /**
     * Crea la excepción con un mensaje específico.
     *
     * @param mensaje detalle del error
     * Complejidad temporal: O(1).
     */
    public FormatoCSVInvalidoException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepción con un mensaje y su causa original.
     *
     * @param mensaje detalle del error
     * @param causa error que originó esta excepción
     * Complejidad temporal: O(1).
     */
    public FormatoCSVInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
