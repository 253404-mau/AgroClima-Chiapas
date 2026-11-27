package com.agroclima.servicios;

import com.agroclima.excepciones.FormatoCSVInvalidoException;
import com.agroclima.modelos.RegistroClimatico;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/**
 * Lee exportaciones CSV de NASA POWER sin depender de una ruta fija ni del orden de sus columnas.
 */
public class LectorCSVNasa {

    /**
     * Carga los registros válidos de un archivo CSV de NASA POWER.
     *
     * @param rutaArchivo ruta al archivo CSV seleccionado por el usuario
     * @param nombreZonaOpcional nombre que se asignará cuando no exista una columna MUNICIPIO
     * @return arreglo dimensionado exactamente al número de registros climáticos válidos
     * @throws FormatoCSVInvalidoException si la ruta, el archivo, el encabezado o sus datos son inválidos
     * Complejidad temporal: O(n * m), donde n es el número de filas y m el ancho promedio de una fila;
     * se recorren los datos dos veces para dimensionar el arreglo exactamente.
     */
    public RegistroClimatico[] cargarDesdeArchivo(String rutaArchivo, String nombreZonaOpcional)
            throws FormatoCSVInvalidoException {
        if (rutaArchivo == null || rutaArchivo.trim().isEmpty()) {
            throw new FormatoCSVInvalidoException("Debe especificar la ruta del archivo CSV.");
        }

        try {
            Path ruta = Path.of(rutaArchivo);
            if (!Files.isRegularFile(ruta) || !Files.isReadable(ruta)) {
                throw new FormatoCSVInvalidoException(
                        "El archivo no existe, no es un archivo regular o no se puede leer: " + rutaArchivo);
            }

            String nombre = ruta.getFileName().toString();
            if (nombre.length() < 4 || !nombre.regionMatches(true, nombre.length() - 4, ".csv", 0, 4)) {
                throw new FormatoCSVInvalidoException("El archivo debe tener extensión .csv: " + rutaArchivo);
            }

            DefinicionCSV definicion = leerDefinicion(ruta);
            int totalRegistros = contarRegistrosValidos(ruta, definicion, nombreZonaOpcional);
            RegistroClimatico[] registros = new RegistroClimatico[totalRegistros];
            int indice = cargarRegistros(ruta, definicion, nombreZonaOpcional, registros);
            if (indice != totalRegistros) {
                throw new FormatoCSVInvalidoException(
                        "El archivo cambió mientras se estaba cargando; inténtelo de nuevo.");
            }
            return registros;
        } catch (InvalidPathException | IOException excepcion) {
            throw new FormatoCSVInvalidoException(
                    "No se pudo leer el archivo CSV: " + rutaArchivo, excepcion);
        }
    }

    /**
     * Lee metadatos y obtiene la definición de columnas ubicada después del bloque de cabecera NASA.
     *
     * @param ruta ruta validada del archivo
     * @return definición de delimitador, columnas y coordenadas de metadatos
     * @throws IOException si ocurre un error de lectura
     * @throws FormatoCSVInvalidoException si no existe un encabezado utilizable
     * Complejidad temporal: O(h), donde h es la cantidad de caracteres de metadatos y encabezado.
     */
    private DefinicionCSV leerDefinicion(Path ruta)
            throws IOException, FormatoCSVInvalidoException {
        boolean dentroDeMetadatos = false;
        String latitud = null;
        String longitud = null;
        int numeroLinea = 0;
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                String limpia = linea.trim();
                if (!limpia.isEmpty() && limpia.charAt(0) == '\uFEFF') {
                    limpia = limpia.substring(1);
                }
                if (limpia.equalsIgnoreCase("-BEGIN HEADER-")) {
                    dentroDeMetadatos = true;
                    continue;
                }
                if (limpia.equalsIgnoreCase("-END HEADER-")) {
                    dentroDeMetadatos = false;
                    continue;
                }
                if (dentroDeMetadatos) {
                    String valorLatitud = extraerValorMetadato(limpia, "Latitude");
                    String valorLongitud = extraerValorMetadato(limpia, "Longitude");
                    if (valorLatitud != null) {
                        latitud = valorLatitud;
                    }
                    if (valorLongitud != null) {
                        longitud = valorLongitud;
                    }
                    continue;
                }
                if (!limpia.isEmpty()) {
                    char separador = detectarSeparador(limpia);
                    String[] columnas = separarCamposCSV(limpia, separador);
                    return new DefinicionCSV(columnas, separador, latitud, longitud, numeroLinea);
                }
            }
        }
        throw new FormatoCSVInvalidoException("No se encontró el encabezado CSV después de los metadatos.");
    }

    /**
     * Extrae el valor de una línea de metadatos con formato «clave: valor».
     *
     * @param linea línea del bloque de metadatos
     * @param clave clave que se desea encontrar
     * @return valor encontrado o {@code null} si la línea no corresponde a la clave
     * Complejidad temporal: O(k), donde k es la longitud de la línea.
     */
    private String extraerValorMetadato(String linea, String clave) {
        if (linea.length() <= clave.length()
                || !linea.regionMatches(true, 0, clave, 0, clave.length())
                || linea.charAt(clave.length()) != ':') {
            return null;
        }
        String valor = linea.substring(clave.length() + 1).trim();
        return valor.isEmpty() ? null : valor;
    }

    /**
     * Elige coma o punto y coma según el delimitador más frecuente fuera de comillas.
     *
     * @param encabezado línea de encabezado CSV
     * @return separador detectado
     * @throws FormatoCSVInvalidoException si el encabezado contiene comillas mal formadas
     * Complejidad temporal: O(m), donde m es la longitud del encabezado.
     */
    private char detectarSeparador(String encabezado) throws FormatoCSVInvalidoException {
        int comas = 0;
        int puntosYComas = 0;
        boolean entreComillas = false;
        for (int indice = 0; indice < encabezado.length(); indice++) {
            char caracter = encabezado.charAt(indice);
            if (caracter == '"') {
                if (entreComillas && indice + 1 < encabezado.length()
                        && encabezado.charAt(indice + 1) == '"') {
                    indice++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (!entreComillas && caracter == ',') {
                comas++;
            } else if (!entreComillas && caracter == ';') {
                puntosYComas++;
            }
        }
        if (entreComillas) {
            throw new FormatoCSVInvalidoException("El encabezado contiene comillas sin cerrar.");
        }
        return puntosYComas > comas ? ';' : ',';
    }

    /**
     * Divide una fila CSV respetando campos entrecomillados y comillas escapadas.
     *
     * @param linea fila CSV
     * @param separador delimitador de campos
     * @return campos en el mismo orden que aparecen en la fila
     * @throws FormatoCSVInvalidoException si las comillas o el contenido de la fila son inválidos
     * Complejidad temporal: O(m), donde m es la longitud de la fila.
     */
    private String[] separarCamposCSV(String linea, char separador) throws FormatoCSVInvalidoException {
        int cantidadCampos = contarCampos(linea, separador);
        String[] campos = new String[cantidadCampos];
        int posicion = 0;
        for (int indiceCampo = 0; indiceCampo < cantidadCampos; indiceCampo++) {
            StringBuilder campo = new StringBuilder();
            if (posicion < linea.length() && linea.charAt(posicion) == '"') {
                posicion++;
                boolean cerrado = false;
                while (posicion < linea.length()) {
                    char caracter = linea.charAt(posicion++);
                    if (caracter == '"') {
                        if (posicion < linea.length() && linea.charAt(posicion) == '"') {
                            campo.append('"');
                            posicion++;
                        } else {
                            cerrado = true;
                            break;
                        }
                    } else {
                        campo.append(caracter);
                    }
                }
                if (!cerrado) {
                    throw new FormatoCSVInvalidoException("La fila contiene un campo entrecomillado sin cerrar.");
                }
                while (posicion < linea.length() && Character.isWhitespace(linea.charAt(posicion))) {
                    posicion++;
                }
                if (posicion < linea.length() && linea.charAt(posicion) != separador) {
                    throw new FormatoCSVInvalidoException("Hay contenido inesperado después de un campo entrecomillado.");
                }
            } else {
                while (posicion < linea.length() && linea.charAt(posicion) != separador) {
                    char caracter = linea.charAt(posicion++);
                    if (caracter == '"') {
                        throw new FormatoCSVInvalidoException("Hay una comilla inesperada en un campo CSV.");
                    }
                    campo.append(caracter);
                }
            }
            campos[indiceCampo] = campo.toString().trim();
            if (posicion < linea.length() && linea.charAt(posicion) == separador) {
                posicion++;
            }
        }
        if (posicion < linea.length()) {
            throw new FormatoCSVInvalidoException("La fila contiene más campos de los esperados.");
        }
        return campos;
    }

    /**
     * Cuenta los campos en una fila mientras valida el balance de comillas.
     *
     * @param linea fila CSV
     * @param separador delimitador de campos
     * @return cantidad de campos, incluyendo los vacíos finales
     * @throws FormatoCSVInvalidoException si hay comillas sin cerrar
     * Complejidad temporal: O(m), donde m es la longitud de la fila.
     */
    private int contarCampos(String linea, char separador) throws FormatoCSVInvalidoException {
        int cantidad = 1;
        boolean entreComillas = false;
        for (int indice = 0; indice < linea.length(); indice++) {
            char caracter = linea.charAt(indice);
            if (caracter == '"') {
                if (entreComillas && indice + 1 < linea.length() && linea.charAt(indice + 1) == '"') {
                    indice++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (!entreComillas && caracter == separador) {
                cantidad++;
            }
        }
        if (entreComillas) {
            throw new FormatoCSVInvalidoException("La fila contiene comillas sin cerrar.");
        }
        return cantidad;
    }

    /**
     * Cuenta registros válidos para crear el arreglo con tamaño exacto.
     *
     * @param ruta archivo CSV
     * @param definicion índices de columnas y delimitador
     * @param nombreZonaOpcional zona alternativa
     * @return cantidad de registros válidos
     * @throws IOException si ocurre un error de lectura
     * @throws FormatoCSVInvalidoException si una fila no cumple el formato
     * Complejidad temporal: O(n * m), donde n es el número de filas y m su ancho promedio.
     */
    private int contarRegistrosValidos(Path ruta, DefinicionCSV definicion, String nombreZonaOpcional)
            throws IOException, FormatoCSVInvalidoException {
        int cantidad = 0;
        int numeroLinea = 0;
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (numeroLinea <= definicion.numeroLineaEncabezado || linea.trim().isEmpty()) {
                    continue;
                }
                if (crearRegistro(linea, definicion, nombreZonaOpcional, numeroLinea) != null) {
                    if (cantidad == Integer.MAX_VALUE) {
                        throw new FormatoCSVInvalidoException("El archivo excede el tamaño máximo de un arreglo.");
                    }
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    /**
     * Crea registros en el arreglo dimensionado previamente.
     *
     * @param ruta archivo CSV
     * @param definicion índices de columnas y delimitador
     * @param nombreZonaOpcional zona alternativa
     * @param registros arreglo destino
     * @return cantidad de elementos escritos
     * @throws IOException si ocurre un error de lectura
     * @throws FormatoCSVInvalidoException si una fila no cumple el formato
     * Complejidad temporal: O(n * m), donde n es el número de filas y m su ancho promedio.
     */
    private int cargarRegistros(Path ruta, DefinicionCSV definicion, String nombreZonaOpcional,
                                RegistroClimatico[] registros)
            throws IOException, FormatoCSVInvalidoException {
        int cantidad = 0;
        int numeroLinea = 0;
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (numeroLinea <= definicion.numeroLineaEncabezado || linea.trim().isEmpty()) {
                    continue;
                }
                RegistroClimatico registro = crearRegistro(
                        linea, definicion, nombreZonaOpcional, numeroLinea);
                if (registro != null) {
                    if (cantidad >= registros.length) {
                        throw new FormatoCSVInvalidoException(
                                "El archivo cambió mientras se estaba cargando; inténtelo de nuevo.");
                    }
                    registros[cantidad++] = registro;
                }
            }
        }
        return cantidad;
    }

    /**
     * Convierte una fila en registro o la descarta si contiene un valor nulo NASA.
     *
     * @param linea fila de datos
     * @param definicion índices de columnas y delimitador
     * @param nombreZonaOpcional zona alternativa
     * @param numeroLinea número de línea para el mensaje de error
     * @return registro válido o {@code null} si una variable climática es nula
     * @throws FormatoCSVInvalidoException si la fila no tiene el formato esperado
     * Complejidad temporal: O(m), donde m es el ancho de la fila.
     */
    private RegistroClimatico crearRegistro(String linea, DefinicionCSV definicion,
                                             String nombreZonaOpcional, int numeroLinea)
            throws FormatoCSVInvalidoException {
        String[] campos = separarCamposCSV(linea, definicion.separador);
        if (campos.length != definicion.cantidadColumnas) {
            throw new FormatoCSVInvalidoException(
                    "La línea " + numeroLinea + " tiene una cantidad de columnas inesperada.");
        }

        double tempMax = leerNumero(campos[definicion.tempMax], "T2M_MAX", numeroLinea);
        double tempMin = leerNumero(campos[definicion.tempMin], "T2M_MIN", numeroLinea);
        double precipitacion = leerNumero(
                campos[definicion.precipitacion], "PRECTOTCORR", numeroLinea);
        double radiacionSolar = leerNumero(
                campos[definicion.radiacionSolar], "ALLSKY_SFC_SW_DWN", numeroLinea);
        double humedad = leerNumero(campos[definicion.humedad], "RH2M", numeroLinea);
        if (esValorNulo(tempMax) || esValorNulo(tempMin) || esValorNulo(precipitacion)
                || esValorNulo(radiacionSolar) || esValorNulo(humedad)) {
            return null;
        }

        int anio = leerEntero(campos[definicion.anio], "YEAR", numeroLinea);
        int mes = leerEntero(campos[definicion.mes], "MO", numeroLinea);
        int dia = leerEntero(campos[definicion.dia], "DY", numeroLinea);
        String fecha = crearFecha(anio, mes, dia, numeroLinea);
        String municipio = resolverMunicipio(campos, definicion, nombreZonaOpcional);
        return new RegistroClimatico(fecha, municipio, tempMax, tempMin,
                precipitacion, radiacionSolar, humedad);
    }

    /**
     * Convierte un campo numérico y reporta errores con el nombre de la columna y línea.
     *
     * @param valor texto del campo
     * @param columna nombre de columna
     * @param numeroLinea número de línea CSV
     * @return valor convertido
     * @throws FormatoCSVInvalidoException si el valor está vacío, no es numérico o no es finito
     * Complejidad temporal: O(k), donde k es la longitud del valor.
     */
    private double leerNumero(String valor, String columna, int numeroLinea)
            throws FormatoCSVInvalidoException {
        try {
            double numero = Double.parseDouble(valor);
            if (!Double.isFinite(numero)) {
                throw new NumberFormatException("El valor no es finito.");
            }
            return numero;
        } catch (NumberFormatException excepcion) {
            throw new FormatoCSVInvalidoException(
                    "Valor inválido en " + columna + " de la línea " + numeroLinea + ".", excepcion);
        }
    }

    /**
     * Convierte un campo entero y reporta errores con el nombre de la columna y línea.
     *
     * @param valor texto del campo
     * @param columna nombre de columna
     * @param numeroLinea número de línea CSV
     * @return valor convertido
     * @throws FormatoCSVInvalidoException si el campo no es un entero válido
     * Complejidad temporal: O(k), donde k es la longitud del valor.
     */
    private int leerEntero(String valor, String columna, int numeroLinea)
            throws FormatoCSVInvalidoException {
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException excepcion) {
            throw new FormatoCSVInvalidoException(
                    "Valor inválido en " + columna + " de la línea " + numeroLinea + ".", excepcion);
        }
    }

    /**
     * Comprueba si un valor corresponde al marcador de dato ausente de NASA POWER.
     *
     * @param valor valor numérico
     * @return {@code true} si es -999
     * Complejidad temporal: O(1).
     */
    private boolean esValorNulo(double valor) {
        return valor == -999.0;
    }

    /**
     * Construye y valida una fecha ISO a partir de sus componentes.
     *
     * @param anio año
     * @param mes mes
     * @param dia día
     * @param numeroLinea número de línea CSV
     * @return fecha en formato YYYY-MM-DD
     * @throws FormatoCSVInvalidoException si los componentes no forman una fecha ISO
     * Complejidad temporal: O(1).
     */
    private String crearFecha(int anio, int mes, int dia, int numeroLinea)
            throws FormatoCSVInvalidoException {
        if (anio < 1 || mes < 1 || mes > 12 || dia < 1 || dia > 31) {
            throw new FormatoCSVInvalidoException(
                    "Fecha inválida en la línea " + numeroLinea + ".");
        }
        int[] diasPorMes = {31, esBisiesto(anio) ? 29 : 28, 31, 30, 31, 30,
                31, 31, 30, 31, 30, 31};
        if (dia > diasPorMes[mes - 1]) {
            throw new FormatoCSVInvalidoException(
                    "Fecha inválida en la línea " + numeroLinea + ".");
        }
        return rellenarCeros(anio, 4) + "-" + rellenarCeros(mes, 2) + "-" + rellenarCeros(dia, 2);
    }

    /**
     * Determina si un año es bisiesto según el calendario gregoriano.
     *
     * @param anio año
     * @return {@code true} si el año es bisiesto
     * Complejidad temporal: O(1).
     */
    private boolean esBisiesto(int anio) {
        return anio % 4 == 0 && (anio % 100 != 0 || anio % 400 == 0);
    }

    /**
     * Completa con ceros a la izquierda hasta el ancho indicado.
     *
     * @param numero número no negativo
     * @param ancho longitud mínima
     * @return número representado con ancho fijo
     * Complejidad temporal: O(ancho).
     */
    private String rellenarCeros(int numero, int ancho) {
        String texto = Integer.toString(numero);
        StringBuilder resultado = new StringBuilder(ancho);
        for (int indice = texto.length(); indice < ancho; indice++) {
            resultado.append('0');
        }
        return resultado.append(texto).toString();
    }

    /**
     * Resuelve la zona usando municipio, nombre indicado, coordenadas de fila y metadatos.
     *
     * @param campos fila ya separada
     * @param definicion índices de columnas y coordenadas de metadatos
     * @param nombreZonaOpcional nombre de zona ingresado por el usuario
     * @return municipio o representación textual de coordenadas
     * Complejidad temporal: O(1).
     */
    private String resolverMunicipio(String[] campos, DefinicionCSV definicion, String nombreZonaOpcional) {
        if (definicion.municipio >= 0 && !campos[definicion.municipio].isEmpty()) {
            return campos[definicion.municipio];
        }
        if (nombreZonaOpcional != null && !nombreZonaOpcional.trim().isEmpty()) {
            return nombreZonaOpcional.trim();
        }
        if (definicion.latitud >= 0 && definicion.longitud >= 0
                && !campos[definicion.latitud].isEmpty() && !campos[definicion.longitud].isEmpty()) {
            return "Latitud: " + campos[definicion.latitud]
                    + ", Longitud: " + campos[definicion.longitud];
        }
        if (definicion.latitudMetadatos != null && definicion.longitudMetadatos != null) {
            return "Latitud: " + definicion.latitudMetadatos
                    + ", Longitud: " + definicion.longitudMetadatos;
        }
        return "Zona sin especificar";
    }

    /**
     * Guarda las posiciones de las columnas necesarias y opcionales del CSV.
     */
    private static final class DefinicionCSV {
        private final int cantidadColumnas;
        private final char separador;
        private final int anio;
        private final int mes;
        private final int dia;
        private final int tempMax;
        private final int tempMin;
        private final int precipitacion;
        private final int radiacionSolar;
        private final int humedad;
        private final int municipio;
        private final int latitud;
        private final int longitud;
        private final String latitudMetadatos;
        private final String longitudMetadatos;
        private final int numeroLineaEncabezado;

        /**
         * Construye los índices de columnas y exige las variables requeridas por el dominio.
         *
         * @param columnas nombres de columnas leídas del encabezado
         * @param separador delimitador CSV
         * @param latitudMetadatos latitud recogida de metadatos, si existe
         * @param longitudMetadatos longitud recogida de metadatos, si existe
         * @throws FormatoCSVInvalidoException si falta una columna requerida
         * Complejidad temporal: O(c²), donde c es la cantidad de columnas requeridas y opcionales.
         */
        private DefinicionCSV(String[] columnas, char separador, String latitudMetadatos,
                              String longitudMetadatos, int numeroLineaEncabezado)
                throws FormatoCSVInvalidoException {
            this.cantidadColumnas = columnas.length;
            this.separador = separador;
            this.anio = exigirColumna(columnas, "YEAR");
            this.mes = exigirColumna(columnas, "MO");
            this.dia = exigirColumna(columnas, "DY");
            this.tempMax = exigirColumna(columnas, "T2M_MAX");
            this.tempMin = exigirColumna(columnas, "T2M_MIN");
            this.precipitacion = exigirColumna(columnas, "PRECTOTCORR");
            this.radiacionSolar = exigirColumna(columnas, "ALLSKY_SFC_SW_DWN");
            this.humedad = exigirColumna(columnas, "RH2M");
            this.municipio = buscarIndiceEstatico(columnas, "MUNICIPIO");
            this.latitud = buscarIndiceEstatico(columnas, "LAT");
            this.longitud = buscarIndiceEstatico(columnas, "LON");
            this.latitudMetadatos = latitudMetadatos;
            this.longitudMetadatos = longitudMetadatos;
            this.numeroLineaEncabezado = numeroLineaEncabezado;
        }

        /**
         * Busca una columna obligatoria y produce un error explícito si no aparece.
         *
         * @param columnas encabezado
         * @param nombre nombre de columna requerida
         * @return índice de la columna
         * @throws FormatoCSVInvalidoException si la columna no está presente
         * Complejidad temporal: O(c), donde c es la cantidad de columnas.
         */
        private static int exigirColumna(String[] columnas, String nombre)
                throws FormatoCSVInvalidoException {
            int indice = buscarIndiceEstatico(columnas, nombre);
            if (indice < 0) {
                throw new FormatoCSVInvalidoException(
                        "Falta la columna requerida " + nombre + " en el encabezado.");
            }
            return indice;
        }

        /**
         * Busca una columna sin depender de mayúsculas/minúsculas ni de un BOM inicial.
         *
         * @param columnas encabezado
         * @param nombre nombre de columna
         * @return índice o -1 cuando no existe
         * Complejidad temporal: O(c), donde c es la cantidad de columnas.
         */
        private static int buscarIndiceEstatico(String[] columnas, String nombre) {
            for (int indice = 0; indice < columnas.length; indice++) {
                String columna = columnas[indice].trim();
                if (indice == 0 && !columna.isEmpty() && columna.charAt(0) == '\uFEFF') {
                    columna = columna.substring(1);
                }
                if (columna.equalsIgnoreCase(nombre)) {
                    return indice;
                }
            }
            return -1;
        }
    }
}
