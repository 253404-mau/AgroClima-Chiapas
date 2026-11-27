package com.agroclima.modelos;

/**
 * Representa un reporte de afectación agrícola recibido por el sistema.
 */
public class ReporteAgricola {
    private int folio;
    private String municipio;
    private String cultivo;
    private String descripcion;
    private String fecha;

    /**
     * Crea un reporte agrícola con todos sus datos.
     *
     * @param folio identificador del reporte
     * @param municipio municipio donde ocurrió la afectación
     * @param cultivo cultivo afectado
     * @param descripcion detalle de la afectación
     * @param fecha fecha del reporte
     * Complejidad temporal: O(1).
     */
    public ReporteAgricola(int folio, String municipio, String cultivo, String descripcion, String fecha) {
        this.folio = folio;
        this.municipio = municipio;
        this.cultivo = cultivo;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    /**
     * Obtiene el folio del reporte.
     *
     * @return folio
     * Complejidad temporal: O(1).
     */
    public int getFolio() {
        return folio;
    }

    /**
     * Actualiza el folio del reporte.
     *
     * @param folio folio
     * Complejidad temporal: O(1).
     */
    public void setFolio(int folio) {
        this.folio = folio;
    }

    /**
     * Obtiene el municipio del reporte.
     *
     * @return municipio
     * Complejidad temporal: O(1).
     */
    public String getMunicipio() {
        return municipio;
    }

    /**
     * Actualiza el municipio del reporte.
     *
     * @param municipio municipio
     * Complejidad temporal: O(1).
     */
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    /**
     * Obtiene el cultivo afectado.
     *
     * @return cultivo
     * Complejidad temporal: O(1).
     */
    public String getCultivo() {
        return cultivo;
    }

    /**
     * Actualiza el cultivo afectado.
     *
     * @param cultivo cultivo
     * Complejidad temporal: O(1).
     */
    public void setCultivo(String cultivo) {
        this.cultivo = cultivo;
    }

    /**
     * Obtiene la descripción de la afectación.
     *
     * @return descripción
     * Complejidad temporal: O(1).
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Actualiza la descripción de la afectación.
     *
     * @param descripcion descripción
     * Complejidad temporal: O(1).
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la fecha del reporte.
     *
     * @return fecha
     * Complejidad temporal: O(1).
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Actualiza la fecha del reporte.
     *
     * @param fecha fecha
     * Complejidad temporal: O(1).
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * Devuelve una representación textual del reporte.
     *
     * @return representación del reporte agrícola
     * Complejidad temporal: O(1), sin considerar el tamaño de las cadenas concatenadas.
     */
    @Override
    public String toString() {
        return "ReporteAgricola{"
                + "folio=" + folio
                + ", municipio='" + municipio + '\''
                + ", cultivo='" + cultivo + '\''
                + ", descripcion='" + descripcion + '\''
                + ", fecha='" + fecha + '\''
                + '}';
    }
}
