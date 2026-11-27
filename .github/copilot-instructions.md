# Instrucciones de Copilot — AgroClima Chiapas

## Contexto y arquitectura

AgroClima Chiapas es una aplicación de consola en Java 17 o superior para analizar datos meteorológicos de NASA POWER y gestionar alertas y reportes agrícolas de Chiapas.

Respeta la arquitectura modular definida en `README.md`:

- `src/com/agroclima/modelos/`: entidades `RegistroClimatico` y `ReporteAgricola`.
- `src/com/agroclima/estructuras/`: implementaciones propias de arreglos, pila, lista doble, cola, max-heap, árbol binario de búsqueda y tabla hash, con sus nodos y algoritmos.
- `src/com/agroclima/servicios/`: lectura y limpieza CSV (`LectorCSVNasa`) y orquestación (`GestorAgroClima`).
- `src/com/agroclima/excepciones/`: excepciones personalizadas.
- `src/com/agroclima/ui/`: interfaz de consola (`MenuConsola`).
- `data/`: conjunto CSV de NASA POWER; `docs/`: documentación y evidencias.

## Reglas técnicas obligatorias

1. No importes ni uses colecciones de `java.util.*`. La única excepción permitida es `java.util.Scanner` para la consola. No uses `ArrayList`, `LinkedList`, `Stack`, `Queue`, `PriorityQueue`, mapas, conjuntos ni equivalentes.
2. Construye las estructuras desde cero con nodos y punteros propios o arreglos estáticos. No agregues dependencias externas.
3. Las únicas bibliotecas adicionales permitidas son `java.io.*` y `java.nio.*` para el manejo del CSV. Evita cualquier otra biblioteca.
4. Escribe nombres de clases, métodos, variables y excepciones en español, con encapsulamiento y diseño orientado a objetos.
5. Usa excepciones personalizadas para los errores del dominio y maneja los errores explícitamente; no ocultes fallos con valores de respaldo.
6. Documenta con Javadoc los métodos y constructores, incluyendo su complejidad temporal Big-O.
7. Conserva compatibilidad con JDK 17+ y actualiza la documentación directamente relacionada cuando cambie el diseño o uso.
