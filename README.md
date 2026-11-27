Descripción General
AgroClima Chiapas es una aplicación de consola desarrollada en Java diseñada para el análisis de datos meteorológicos satelitales y la gestión de alertas tempranas en regiones agrícolas de Chiapas, México. Enmarcado dentro de los retos de observación terrestre del NASA International Space Apps Challenge, el sistema ingesta registros reales provenientes del proyecto NASA POWER (Prediction Of Worldwide Energy Resources) para evaluar variables críticas como temperatura máxima, temperatura mínima, precipitación acumulada, radiación solar y humedad relativa.

El propósito central del proyecto es ofrecer una herramienta de soporte técnico tanto para productores agrícolas como para instancias de protección civil, permitiendo identificar olas de calor, priorizar riesgos hidrometeorológicos y gestionar reportes ciudadanos mediante un motor de procesamiento en memoria primaria de alta eficiencia.

Arquitectura Técnica y Estructuras de Datos
Para garantizar un rendimiento óptimo sin depender de motores de bases de datos externos ni de librerías prefabricadas de colecciones, la arquitectura del sistema implementa siete estructuras de datos fundamentales desarrolladas íntegramente desde cero mediante punteros, nodos y arreglos estáticos propios:

Catálogo Histórico (Arreglo Estático): Almacena los registros en memoria contigua y permite combinar arreglos de varias cargas. Implementa MergeSort por temperatura máxima, QuickSort cronológico por fecha y Búsqueda Binaria por fecha. La búsqueda binaria es O(log n) sobre datos ordenados; la primera búsqueda tras una modificación ordena previamente el catálogo.

Monitor de Lecturas Recientes (Pila / Stack LIFO): `PilaAlertas` conserva las observaciones satelitales en nodos enlazados y permite agregar, consultar o retirar la lectura más reciente en O(1), así como obtener las últimas N sin modificar la pila.

Bitácora de Olas de Calor (Lista Enlazada Doble): `ListaOlasCalor` administra dinámicamente registros sobre el umbral térmico. Permite insertar en ambos extremos en O(1), cargar eventos desde el catálogo y eliminarlos por fecha y municipio recorriendo la lista en O(n).

Ventanilla de Atención Agrícola (Cola / Queue FIFO): `ColaReportes` procesa reportes en orden de llegada mediante nodos enlazados; encolar, consultar el frente y desencolar toman O(1).

Despacho de Emergencias (Cola con Prioridad / Max-Heap): `ColaPrioridadEmergencias` usa un arreglo redimensionable y prioriza mayor precipitación diaria; en caso de empate, mayor temperatura máxima. Insertar y extraer toman O(log n), consultar el máximo O(1), y obtener el Top N no altera el montículo.

Indexación y Estadísticas (Árbol Binario de Búsqueda / BST): `ArbolClimaticoBST` organiza registros por radiación solar y fecha, conserva días con radiación repetida y permite eliminar nodos usando su sucesor In-Order. Sus recorridos In-Order y Pre-Order, el promedio Post-Order y el filtrado por municipio recorren el árbol en O(n); las operaciones de búsqueda son O(log n) promedio y O(n) en el peor caso.

Consultas Geográficas y Temporales (Tabla Hash / HashMap): `TablaHashMunicipios` usa una función hash polinómica, encadenamiento separado y redimensionamiento al siguiente tamaño primo cuando el factor de carga supera 0.75. Cada clave normalizada conserva todos sus registros en una lista propia; la búsqueda de claves es O(1) promedio, además del costo de devolver el arreglo con sus registros.

Estructura del Repositorio
El código fuente y los recursos del proyecto se encuentran organizados bajo una arquitectura modular orientada a objetos:

data/: Contiene el archivo de datos reales en formato CSV (nasa_power_chiapas_2026.csv) extraído de NASA POWER y sanitizado para su ingesta.

docs/: Aloja el reporte técnico final en formato PDF, diagramas de arquitectura UML, trazas de memoria y evidencias de ejecución de cada módulo.

src/com/agroclima/modelos/: Define las entidades del dominio (RegistroClimatico y ReporteAgricola).

src/com/agroclima/estructuras/: Contiene la implementación pura de las siete estructuras de datos, sus respectivos nodos y algoritmos de ordenamiento y búsqueda. Incluye `CatalogoArreglo`, `PilaAlertas`, `ListaOlasCalor`, `ColaReportes`, `ColaPrioridadEmergencias`, `ArbolClimaticoBST` y `TablaHashMunicipios`.

src/com/agroclima/servicios/: Incluye el lector y limpiador de archivos CSV (LectorCSVNasa) junto con el orquestador central de operaciones (GestorAgroClima). El lector recibe la ruta del CSV en tiempo de ejecución, reconoce el bloque de metadatos NASA POWER y detecta las columnas por nombre, independientemente de su orden.

src/com/agroclima/excepciones/: Agrupa las excepciones personalizadas para el control seguro de desbordamientos, estructuras vacías y registros no encontrados.

src/com/agroclima/ui/: Proporciona la interfaz interactiva de usuario en consola (MenuConsola).

Requisitos e Instrucciones de Ejecución
El proyecto está desarrollado en Java (JDK 17 o superior) y no requiere dependencias ni gestores de paquetes externos para su compilación.

Para ejecutar la aplicación desde una terminal, ubíquese en la raíz del repositorio, compile los archivos fuente hacia un directorio de salida y ejecute la clase principal:

Bash
mkdir -p bin
javac -d bin -sourcepath src src/com/agroclima/Main.java
java -cp bin com.agroclima.Main
La carga de datos debe recibir la ruta del archivo CSV elegida por el usuario; no se codifica una ruta única en el lector. `LectorCSVNasa.cargarDesdeArchivo(rutaArchivo, nombreZonaOpcional)` valida y carga las filas válidas de una exportación NASA POWER. El resultado se puede inicializar en `CatalogoArreglo` y combinar con registros de archivos adicionales durante la ejecución.

Contexto Académico y Equipo de Desarrollo
Este software fue desarrollado como Proyecto Integrador para la asignatura de Estructura de Datos del programa de Ingeniería en Tecnologías de la Información e Innovación Digital (IT2iD) en la Universidad Politécnica de Chiapas (UPChiapas), durante el periodo cuatrimestral C3-2026.

El desarrollo fue ejecutado bajo una metodología colaborativa en GitHub con revisión cruzada de código, dividiendo la arquitectura entre tres integrantes responsables de las estructuras lineales y algoritmos de ordenamiento, las estructuras jerárquicas y tablas hash, y la integración de servicios junto con el aseguramiento de calidad.
