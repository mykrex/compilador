# Herramientas de IA

## Índice

1. [Overview](01_overview.md)
2. [Herramientas](02_herramientas.md)
3. [Análisis léxico](03_lexico.md)
4. [Análisis sintáctico](04_sintaxis.md)
5. [Análisis semántico](05_semantica.md)
6. [Código intermedio](06_codigo_intermedio.md)
7. [Memoria virtual](07_memoria_virtual.md)
8. [Máquina virtual](08_maquina_virtual.md)
9. [Testing](09_testing.md)
10. **Herramientas de IA** (este capítulo)
11. [Guía de uso](11_guia_de_uso.md)

---

## Entrega 1: Scanner, Parser y Test-Plan

**Herramienta:** Claude (Anthropic), modelo Opus 5.5

| Actividad                | Uso de la IA                                                                              | Trabajo propio / verificación                                                  |
| ------------------------ | ----------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ |
| Revisión de la gramática | Detección del `;` en `<F_call>`, explicación de BNF vs EBNF y propuesta de modificaciones | Decisión de qué modificaciones aplicar y contraste con los diagramas oficiales |
| Gramática `.g4`          | Transcripción de la CFG a EBNF por bloques                                                | Prueba de cada bloque en el ANTLR Preview                                      |
| Código de soporte        | Generación de `Main`, `BabyDuckAnalyzer`, `ErrorCollector` y las clases de prueba         | Ejecución de las pruebas y revisión de resultados                              |
| Test-Plan                | Propuesta de los casos léxicos y sintácticos                                              | Selección de los casos y ejecución                                             |

## Entrega 2: Semántica de variables (cubo semántico, directorio de funciones y tablas de variables)

**Herramienta:** Claude (Anthropic), modelo Opus 5.5

La forma de trabajo fue por bloques que se podían probar antes de seguir. Para cada decisión, la IA presentó alternativas con sus ventajas y desventajas y una recomendación; la decisión final fue propia.

| Actividad                        | Uso de la IA                                                                                                                                                                                                            | Trabajo propio / verificación                                                                      |
| -------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------- |
| Reglas semánticas del lenguaje   | Comparación de alternativas: tipo `bool` frente a enteros 0/1, resultado de la división, conversiones entre `int` y `float`                                                                                             | Decisión de cada regla (por ejemplo, que `/` siempre dé `float` y que no se permita `int ← float`) |
| Cubo semántico                   | Comparación de estructuras (`EnumMap`, arreglo 3D, `HashMap` con llave compuesta, `switch`); generación de `Type`, `Op`, `SemanticCube` y `SemanticCubeTest`                                                            | Elección de `EnumMap`; integración en el proyecto y ejecución de las pruebas                       |
| Directorio y tablas de variables | Comparación de `HashMap`, `LinkedHashMap` y `LinkedList`; opciones para las globales, los parámetros y los duplicados; generación de `VariableInfo`, `VariableTable`, `FunctionInfo`, `FunctionDirectory` y sus pruebas | Elección de cada estructura; revisión                                                              |
| Puntos neurálgicos               | Comparación entre Listener y Visitor; generación de `SemanticAnalyzer`                                                                                                                                                  | Elección del Visitor; revisión del código                                                          |
| Validaciones de uso              | Reglas de llamadas, `return`, caminos sin `return` y código inalcanzable lenguajes                                                                                                                                      | Decisión de las reglas (ej. revisar todos los caminos)                                             |
| Pruebas                          | Propuesta de los casos `.bd` válidos e inválidos y de la clase `SemanticTest`                                                                                                                                           | Ejecución de las pruebas                                                                           |

## Entrega 3: Código de expresiones y estatutos (pilas, fila de cuádruplos y traducción)

**Herramienta:** Claude (Anthropic), modelo Opus 5.5

La forma de trabajo fue que la IA propuso un plan por bloques y, antes de programar, las decisiones de diseño con sus ventajas, desventajas y una recomendación. Cada decisión se tomó de forma propia y, en varios casos, se aceptó con condiciones adicionales que después se implementaron y probaron.

| Actividad                        | Uso de la IA                                                                                                                                                                  | Trabajo propio / verificación                                                                                                                               |
| -------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Arquitectura                     | Opciones: generar en una clase aparte llamada desde el Visitor o en un segundo recorrido; pilas como única fuente de tipos o en paralelo al valor de retorno                  | Elección de la clase aparte y de las pilas como única fuente, con condiciones: mismos mensajes de error, sin errores en cadena, pila de tipos encapsulada   |
| Representación de los cuádruplos | Opciones para los operandos (nombres, direcciones, dos representaciones) y para los operadores (enum existente, enum nuevo con códigos, enteros)                              | Elección de operandos como objetos con clase y métodos de fábrica, tipo interno para letreros y enum con códigos fijos; preparación para la memoria virtual |
| Algoritmo de expresiones         | Explicación del fondo falso con el Visitor; detección de que también se necesita en los argumentos de una llamada                                                             | Decisión de seguir el algoritmo de clase (revisar el tope después de cada operando) y de los casos de prueba de paréntesis y asociatividad                  |
| Signo y constantes               | Comparación entre `UMINUS`, `0 - x` y constante negativa                                                                                                                      | Decisión: constante negativa cuando el signo va pegado, `UMINUS` en los demás casos; revisión de constantes que no caben, con signo                         |
| Código                           | Generación del paquete `intermediate` (operandos, cuádruplos, fila, generador) y de los cambios a `Type`, `SemanticAnalyzer`, `BabyDuckAnalyzer` y `Main`                     | Integración en el proyecto; ejecución de `mvn test`                                                                                                         |
| Verificación                     | Comparación, carácter por carácter, de la lista de errores (mensaje, línea y columna) antes y después del cambio, sobre las pruebas semánticas y dos programas con 49 errores | Revisión de los resultados                                                                                                                                  |
| Pruebas                          | `QuadrupleGeneratorTest` y propuesta de los casos de cuádruplos                                                                                                               | Selección de los casos que debía cubrir cada regla                                                                                                          |

## Entrega 4: Estatutos no lineales, funciones y direcciones virtuales

**Herramienta:** Claude Code (Anthropic), modelo Opus 5.5, y CLI dentro del editor

**Forma de trabajo.** La herramienta trabajó sobre el repositorio con reglas fijas: proponer
opciones con ventajas, desventajas y una recomendación antes de cada decisión de diseño; El trabajo se dividió en cuatro
bloques (direcciones, saltos, funciones y documentación); al terminar cada uno, las pruebas se
corrieron en IntelliJ (120, 122 y 123 pruebas, sin fallas).

| Actividad               | Uso de la IA                                                                                                                                                                                   | Trabajo propio / verificación                                                                                                                                                                                                                                   |
| ----------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Distribución de memoria | Opciones para los rangos de direcciones, la reutilización de temporales, los códigos nuevos y los operandos que no son direcciones                                                             | Elección de cada opción, con precisiones: la tabla de constantes usa el valor convertido; los parámetros reciben dirección antes que las locales; ninguna variable sin dirección llega a un cuádruplo; los tamaños se guardan antes de reiniciar los contadores |
| Saltos                  | Plan con el algoritmo de clase (pila de saltos y relleno) y su implementación                                                                                                                  | Revisión del plan y ejecución de las pruebas                                                                                                                                                                                                                    |
| Funciones               | Plan de `GOTO` a main, `ERA`, `PARAM`, `GOSUB`, `RETURN`, `ENDFUNC`, tamaños y liberación de la tabla local                                                                                    | Precisiones antes de implementar: generar `ERA`, `PARAM` y `GOSUB` después de evaluar todos los argumentos (por las llamadas anidadas), `PARAM` en orden y sin copia del resultado cuando la llamada es un estatuto; casos de prueba que lo demuestran          |
| Código                  | Generación de `VirtualMemory`, `ConstantTable`, `Segment`, `MemorySize` y de los cambios al generador, al analizador y al directorio                                                           | Integración y ejecución de las pruebas en IntelliJ                                                                                                                                                                                                              |
| Pruebas                 | Programas Q06, Q08, Q09 y Q10 con su fila esperada en nombres y en direcciones, calculada a mano; `VirtualMemoryTest`                                                                          | Revisión de los casos y ejecución                                                                                                                                                                                                                               |
| Puntos neurálgicos      | Propuesta de la numeración secuencial con su tabla de equivalencias; diagramas nuevos (`<CONDITION>`, `<CYCLE>`, `<F_Call>`, `<Return>`) en `.drawio`, conservando las ediciones hechas a mano | Correcciones a la tabla: el punto de condición se comparte entre `if` y `while`, la revisión de todos los caminos se queda donde la hace el código, y el código inalcanzable queda como regla sin número; exportación de las imágenes                           |

## Entrega 5: Máquina virtual y memoria de ejecución

**Herramienta:** Claude Code (Anthropic), modelo Opus 5.5, y CLI dentro del editor

**Forma de trabajo.** Las mismas reglas que en la entrega 4. La herramienta revisó lo que ya estaba preparado en el repositorio, y propuso un plan por bloques. El
plan se aprobó con ajustes propios. Al terminar cada bloque, las pruebas se corrieron en IntelliJ
(124, 129, 129 y 139 pruebas, sin fallas) antes de seguir.

| Actividad             | Uso de la IA                                                                                                                        | Trabajo propio / verificación                                                                                                                                                             |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Operandos sin nombres | Detección de que `ERA`, `GOSUB`, `PARAM` y los saltos dependían de nombres o de `k`; opciones para resolverlo                       | Elección de llevar números en la fila con direcciones (inicio de la función y dirección del parámetro); actualización del pseudocódigo y del diagrama de la llamada                       |
| Valores sin asignar   | Opciones: error de ejecución o valor 0 por defecto                                                                                  | Diseño propio: error de ejecución, con arreglos primitivos y un `BitSet` por arreglo que marca las casillas con valor                                                                     |
| Memoria de ejecución  | Generación de `MemoryBlock`, `ActivationRecord`, `ExecutionMemory`, `RuntimeError` y de la tabla única de rangos en `VirtualMemory` | Verificación, con búsquedas en el código, de que el paquete `vm` no repite números de rangos y traduce solo con `rangeOf` y `cellOf`                                                      |
| Máquina virtual       | Generación de `VirtualMachine` (ciclo con `switch` por código) y de su integración en `Main`                                        | Corrección del plan: `PRINT` sin espacio automático, como se decidió en la entrega 3; decisión de las secuencias de escape que se interpretan (`\n`, `\t`, `\"`, `\\`) y de documentarlas |
| Pruebas               | `ExecutionMemoryTest`, `VirtualMachineTest` y programas de ejecución                                                                | Revisión de los casos y ejecución en IntelliJ                                                                                                                                             |

---

## Navegación

- Anterior: [← Testing](09_testing.md)
- Siguiente: [Guía de uso →](11_guia_de_uso.md)
