# AgroClima Chiapas — guía para agentes

AgroClima Chiapas es una aplicación de consola Java 17+ que procesa datos de NASA POWER y gestiona alertas meteorológicas y reportes agrícolas. Consulta `README.md` como referencia del contexto, ejecución y diseño.

## Arquitectura

- `src/com/agroclima/modelos/`: entidades del dominio.
- `src/com/agroclima/estructuras/`: siete estructuras desarrolladas desde cero (arreglo estático, pila, lista doble, cola FIFO, max-heap, árbol binario de búsqueda y tabla hash) y sus algoritmos/nodos.
- `src/com/agroclima/servicios/`: lector/limpiador CSV y orquestador.
- `src/com/agroclima/excepciones/`: errores personalizados.
- `src/com/agroclima/ui/`: menú de consola.
- `data/` y `docs/`: datos de NASA POWER y documentación/evidencias.

## Restricciones obligatorias

- Prohibido importar o utilizar estructuras de colección de `java.util.*`; solo se permite `java.util.Scanner` para la consola.
- Implementa las estructuras con nodos y punteros propios o arreglos estáticos. Sin dependencias externas.
- Para bibliotecas, permite únicamente `java.io.*`, `java.nio.*` (CSV) y `java.util.Scanner` (consola).
- Código y nombres en español; aplica POO, encapsulamiento y excepciones personalizadas con manejo explícito.
- Añade Javadoc a cada método y constructor con su complejidad temporal Big-O.
- Mantén compatibilidad con JDK 17 o superior y actualiza documentación relacionada con los cambios.
