package com.agroclima.modelos;

/**
 * Representa las variables climáticas registradas para un municipio y una fecha.
 */
public class RegistroClimatico {
    private String fecha;
    private String municipio;
    private double tempMax;
    private double tempMin;
    private double precipitacion;
    private double radiacionSolar;
    private double humedad;

    /**
     * Crea un registro climático con todos sus datos.
     *
     * @param fecha fecha con formato YYYY-MM-DD
     * @param municipio municipio del registro
     * @param tempMax temperatura máxima
     * @param tempMin temperatura mínima
     * @param precipitacion precipitación acumulada
     * @param radiacionSolar radiación solar
     * @param humedad humedad relativa
     * Complejidad temporal: O(1).
     */
    public RegistroClimatico(String fecha, String municipio, double tempMax, double tempMin,
                             double precipitacion, double radiacionSolar, double humedad) {
        this.fecha = fecha;
        this.municipio = municipio;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
        this.precipitacion = precipitacion;
        this.radiacionSolar = radiacionSolar;
        this.humedad = humedad;
    }

    /**
     * Obtiene la fecha del registro.
     *
     * @return fecha con formato YYYY-MM-DD
     * Complejidad temporal: O(1).
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Actualiza la fecha del registro.
     *
     * @param fecha fecha con formato YYYY-MM-DD
     * Complejidad temporal: O(1).
     */
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene el municipio del registro.
     *
     * @return municipio
     * Complejidad temporal: O(1).
     */
    public String getMunicipio() {
        return municipio;
    }

    /**
     * Actualiza el municipio del registro.
     *
     * @param municipio municipio
     * Complejidad temporal: O(1).
     */
    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    /**
     * Obtiene la temperatura máxima.
     *
     * @return temperatura máxima
     * Complejidad temporal: O(1).
     */
    public double getTempMax() {
        return tempMax;
    }

    /**
     * Actualiza la temperatura máxima.
     *
     * @param tempMax temperatura máxima
     * Complejidad temporal: O(1).
     */
    public void setTempMax(double tempMax) {
        this.tempMax = tempMax;
    }

    /**
     * Obtiene la temperatura mínima.
     *
     * @return temperatura mínima
     * Complejidad temporal: O(1).
     */
    public double getTempMin() {
        return tempMin;
    }

    /**
     * Actualiza la temperatura mínima.
     *
     * @param tempMin temperatura mínima
     * Complejidad temporal: O(1).
     */
    public void setTempMin(double tempMin) {
        this.tempMin = tempMin;
    }

    /**
     * Obtiene la precipitación acumulada.
     *
     * @return precipitación
     * Complejidad temporal: O(1).
     */
    public double getPrecipitacion() {
        return precipitacion;
    }

    /**
     * Actualiza la precipitación acumulada.
     *
     * @param precipitacion precipitación
     * Complejidad temporal: O(1).
     */
    public void setPrecipitacion(double precipitacion) {
        this.precipitacion = precipitacion;
    }

    /**
     * Obtiene la radiación solar.
     *
     * @return radiación solar
     * Complejidad temporal: O(1).
     */
    public double getRadiacionSolar() {
        return radiacionSolar;
    }

    /**
     * Actualiza la radiación solar.
     *
     * @param radiacionSolar radiación solar
     * Complejidad temporal: O(1).
     */
    public void setRadiacionSolar(double radiacionSolar) {
        this.radiacionSolar = radiacionSolar;
    }

    /**
     * Obtiene la humedad relativa.
     *
     * @return humedad
     * Complejidad temporal: O(1).
     */
    public double getHumedad() {
        return humedad;
    }

    /**
     * Actualiza la humedad relativa.
     *
     * @param humedad humedad relativa
     * Complejidad temporal: O(1).
     */
    public void setHumedad(double humedad) {
        this.humedad = humedad;
    }

    /**
     * Devuelve una representación textual con las variables del registro.
     *
     * @return representación del registro climático
     * Complejidad temporal: O(1), sin considerar el tamaño de las cadenas concatenadas.
     */
    @Override
    public String toString() {
        return "RegistroClimatico{"
                + "fecha='" + fecha + '\''
                + ", municipio='" + municipio + '\''
                + ", tempMax=" + tempMax
                + ", tempMin=" + tempMin
                + ", precipitacion=" + precipitacion
                + ", radiacionSolar=" + radiacionSolar
                + ", humedad=" + humedad
                + '}';
    }
}
