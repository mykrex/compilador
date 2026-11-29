# Testing

## Índice

1. [Overview](01_overview.md)
2. [Herramientas](02_herramientas.md)
3. [Análisis léxico](03_lexico.md)
4. [Análisis sintáctico](04_sintaxis.md)
5. [Análisis semántico](05_semantica.md)
6. [Código intermedio](06_codigo_intermedio.md)
7. [Memoria virtual](07_memoria_virtual.md)
8. [Máquina virtual](08_maquina_virtual.md)
9. **Testing** (este capítulo)
10. [Herramientas de IA](10_herramientas_ia.md)
11. [Guía de uso](11_guia_de_uso.md)

---

## Estrategia del Test-Plan

Las pruebas validan por separado cada fase implementada:

| Fase              | Clase de prueba                                                                  | Qué verifica                                                                                                                                                                                    |
| ----------------- | -------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Léxica            | `LexerTest.java`                                                                 | La secuencia exacta de tokens que genera una entrada, o que produzca un error léxico                                                                                                            |
| Sintáctica        | `ParserTest.java`                                                                | Que un programa completo se acepte sin errores, o que produzca un error sintáctico                                                                                                              |
| Semántica         | `SemanticCubeTest`, `VariableTableTest`, `FunctionDirectoryTest`, `SemanticTest` | Estructuras semánticas y programas válidos o con un error semántico (casos en [Análisis semántico: Pruebas](05_semantica.md#pruebas))                                                           |
| Código intermedio | `QuadrupleGeneratorTest`, `VirtualMemoryTest`, `QuadrupleTest`                   | Pilas, saltos, fila y tipos de los temporales; direcciones virtuales; fila de cuádruplos de programas completos ([Casos de prueba de código intermedio](#casos-de-prueba-de-código-intermedio)) |
| Ejecución         | `ExecutionMemoryTest`, `VirtualMachineTest`                                      | Traducción de direcciones y registros de activación; salida o error de ejecución de programas completos ([Casos de prueba de ejecución](#casos-de-prueba-de-ejecución))                       |

Criterios:

- **Casos válidos:** deben analizarse con **cero errores**.
- **Casos inválidos:** deben producir al menos un error, y **el primero debe ser de la fase que se prueba** (léxico en `LexerTest`, sintáctico en `ParserTest`). Así una prueba de sintaxis no pasa "por accidente" debido a un error del lexer.
- Cada caso inválido contiene **un solo error intencional**, para identificar claramente la causa.
- Los casos de sintaxis son archivos `.bd` en `src/test/resources/sintaxis/valid` e `invalid`. Cada archivo inicia con un comentario que describe qué valida.

## Ejecución

```bash
mvn test
```

Resultado esperado (todas las fases):

```
Tests run: 146, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Casos de prueba léxicos

### Válidos

| ID  | Entrada                                                                  | Tokens esperados                                                         | Resultado |
| --- | ------------------------------------------------------------------------ | ------------------------------------------------------------------------ | --------- |
| L01 | `program main end void var print int float while do if else read return` | `PROGRAM MAIN END VOID VAR PRINT INT FLOAT WHILE DO IF ELSE READ RETURN` | ✓         |
| L02 | `_X_ _Contador_ _A1_b_ _A__`                                             | `ID ID ID ID`                                                            | ✓         |
| L03 | `0 42 3.14 10.0`                                                         | `CTE_INT CTE_INT CTE_FLOAT CTE_FLOAT`                                    | ✓         |
| L04 | `= == != < > + - * /`                                                    | `ASSIGN EQ NEQ LT GT PLUS MINUS MULT DIV`                                | ✓         |
| L05 | `; , : { } ( ) [ ]`                                                      | `SEMI COMMA COLON LBRACE RBRACE LPAREN RPAREN LBRACKET RBRACKET`         | ✓         |
| L06 | `"hola" "" "dice \"hola\""`                                              | `CTE_STRING CTE_STRING CTE_STRING`                                       | ✓         |
| L07 | `_X_=_Y_+1; // comentario` + salto de línea + `_Y_`                      | `ID ASSIGN ID PLUS CTE_INT SEMI ID`                                      | ✓         |

- **L04** comprueba la regla de coincidencia más larga: `==` y `!=` no se separan.
- **L07** comprueba que no se requieren espacios entre tokens y que los comentarios se descartan.

### Inválidos

| ID  | Entrada | Motivo                                   | Error obtenido                        | Resultado |
| --- | ------- | ---------------------------------------- | ------------------------------------- | --------- |
| L08 | `_x_`   | Minúscula después del `_` inicial        | `token recognition error at: '_x'`    | ✓         |
| L09 | `_X`    | Falta el `_` final                       | `token recognition error at: '_X'`    | ✓         |
| L10 | `_9A_`  | Dígito después del `_` inicial           | `token recognition error at: '_9'`    | ✓         |
| L11 | `3.`    | Flotante sin parte decimal               | `token recognition error at: '.'`     | ✓         |
| L12 | `"hola` | Letrero sin cerrar                       | `token recognition error at: '"hola'` | ✓         |
| L13 | `@ # !` | Caracteres que no pertenecen al lenguaje | `token recognition error at: '@'`     | ✓         |

## Casos de prueba sintácticos

### Válidos

| ID  | Archivo                         | Qué valida                                                                                                                                        | Resultado |
| --- | ------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| S01 | `S01_programa_minimo.bd`        | Programa mínimo: sin variables, sin funciones y `main` vacío                                                                                      | ✓         |
| S02 | `S02_variables_y_funciones.bd`  | Variables globales de varios tipos; función `void` sin parámetros; función `int` con parámetros, variables locales y `return` con y sin expresión | ✓         |
| S03 | `S03_expresiones.bd`            | Precedencia, paréntesis, signo unario en id, constante, paréntesis y llamada; llamadas dentro de expresiones                                      | ✓         |
| S04 | `S04_condicion.bd`              | `if` sin `else`, con `else` y anidado; operadores `>`, `<`, `==`, `!=`                                                                            | ✓         |
| S05 | `S05_ciclo_y_entrada_salida.bd` | `while`, `read`, `print` con letreros y expresiones, bloque `[ ]` (incluido uno vacío)                                                            | ✓         |
| S06 | `S06_programa_integral.bd`      | Programa completo (factorial iterativo) que combina todas las construcciones y comentarios                                                        | ✓         |

Programa S06:

```
// S06: Programa integral (factorial iterativo) que combina todo:
//      variables, funciones, ciclo, condición, E/S y comentarios
program _Factorial_ ;
var _Num_, _Res_ : int;

int _Fact_(_N_ : int) [
    var _Acc_ : int;
    {
        _Acc_ = 1;
        while (_N_ > 1) do {
            _Acc_ = _Acc_ * _N_;
            _N_ = _N_ - 1;
        };
        return _Acc_;
    }
];

void _Muestra_(_V_ : int) [
    {
        if (_V_ == 0) {
            print("resultado cero");
        } else {
            print("resultado:", _V_);
        };
    }
];

main {
    read(_Num_);
    _Res_ = _Fact_(_Num_);   // llamada dentro de una asignación
    _Muestra_(_Res_);        // llamada como estatuto
}
end
```

<!-- Agregar aquí la captura del árbol de parseo de S06 (ANTLR Preview) -->

### Inválidos

| ID  | Archivo                             | Entrada relevante                      | Motivo                                                          | Primer error obtenido                | Resultado |
| --- | ----------------------------------- | -------------------------------------- | --------------------------------------------------------------- | ------------------------------------ | --------- |
| S07 | `S07_falta_punto_y_coma.bd`         | `_X_ = 5`                              | Falta `;` en una asignación                                     | línea 6:4 `missing ';' at 'print'`   | ✓         |
| S08 | `S08_ciclo_sin_body.bd`             | `while (_X_ != 0) do _X_ = _X_ - 1; ;` | Sintaxis del diagrama original; el ciclo ahora exige `{ }` (M2) | línea 6:24 `missing '{' at '_X_'`    | ✓         |
| S09 | `S09_condicion_sin_punto_y_coma.bd` | `if (...) { ... } else { ... }`        | Falta el `;` que cierra la condición                            | línea 6:4 `missing ';' at 'print'`   | ✓         |
| S10 | `S10_parentesis_sin_cerrar.bd`      | `_X_ = (_A_ + 2 * 3;`                  | Paréntesis sin cerrar                                           | línea 5:22 `missing ')' at ';'`      | ✓         |
| S11 | `S11_relacionales_encadenados.bd`   | `if (_A_ < _B_ < _C_)`                 | Solo se permite un operador relacional por expresión            | línea 6:18 `mismatched input '<'`    | ✓         |
| S12 | `S12_orden_de_declaraciones.bd`     | `void _F_() ...` antes de `var`        | Las variables globales deben declararse antes de las funciones  | línea 5:0 `extraneous input 'var'`   | ✓         |
| S13 | `S13_falta_end.bd`                  | Programa sin `end`                     | Falta la palabra reservada final                                | línea 6:0 `missing 'end' at '<EOF>'` | ✓         |

- **S08** es la evidencia de la modificación M2 ([Modificaciones a la especificación](04_sintaxis.md#modificaciones-a-la-especificación)): la sintaxis anterior ya no se acepta.
- **S08, S11 y S12** generan errores adicionales en cascada por la recuperación de errores de ANTLR; se reporta solo el primero, que indica la causa real.

## Cobertura

| Construcción                         | Casos válidos | Casos inválidos |
| ------------------------------------ | ------------- | --------------- |
| Estructura del programa              | S01, S06      | S12, S13        |
| Declaración de variables             | S02, S03, S06 | S12             |
| Funciones y parámetros               | S02, S03, S06 | —               |
| Asignación                           | S02–S06       | S07             |
| Condición                            | S04, S06      | S09             |
| Ciclo                                | S05, S06      | S08             |
| `print` / `read`                     | S02, S05, S06 | —               |
| `return` (con y sin valor)           | S02, S03, S06 | —               |
| Llamada como estatuto y en expresión | S02, S03, S06 | —               |
| Expresiones y precedencia            | S03           | S10, S11        |
| Bloque `[ ]`                         | S05           | —               |
| Tokens y expresiones regulares       | L01–L07       | L08–L13         |

## Casos de prueba de código intermedio

- `QuadrupleGeneratorTest`: pilas y fila sin el parser (algoritmo con y sin fondo falso, asociatividad, tipo de cada temporal, errores por las pilas, signo, asignación, límites de constantes, códigos de operadores, saltos de un `while` con `if-else`, formatos de impresión, y `ERA`/`PARAM`/`GOSUB` con nombres o con números según el estilo).
- `VirtualMemoryTest`: base de cada segmento y tipo, reinicio de locales y temporales por función, rango lleno reportado una vez, constantes con el mismo valor en la misma dirección, nombre único de los temporales y rechazo de una variable sin dirección.
- `FunctionDirectoryTest`: al liberar la tabla local se conservan parámetros con dirección, inicio y tamaños.
- `QuadrupleTest`, sobre `src/test/resources/quads/`:
  - **Válidos:** sin errores, y la fila en estilo SYMBOLIC (nombres) igual al bloque `// cuadruplos:` del archivo; si el archivo trae el bloque `// direcciones:`, también la fila en estilo ADDRESS (códigos y direcciones). Se compara texto, ignorando espacios repetidos.
  - **Inválidos:** cada `// esperado:` es un error semántico, en orden, y la fila es nula.

```
_X_ = _A_ * (_B_ + _C_);        // en Q01
// cuadruplos:
// 0 GOTO _ _ 1
// 1 + _B_ _C_ t1
// 2 * _A_ t1 t2
// 3 = t2 _ _X_
```

| ID  | Qué valida                                                                                                                                     | Resultado |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------- | --------- |
| Q01 | `_A_ * (_B_ + _C_)`, `(_A_ + _B_) * _C_`, `_A_ - (_B_ - _C_)`, `_A_ - _B_ - _C_`                                                               | ✓         |
| Q02 | `-2`, `-_A_`, `-(_A_ + 1)`, `_A_ - -2`, `+_A_`, `-2147483648`, `-(2)`                                                                          | ✓         |
| Q03 | Precedencia mixta y los cuatro relacionales en `print`                                                                                         | ✓         |
| Q04 | Letreros, varios elementos, escapes y un `PRINTLN` por estatuto                                                                                | ✓         |
| Q05 | `read`, promoción `int → float` sin conversión y división                                                                                      | ✓         |
| Q06 | Funciones `void` y con valor, llamada como estatuto y en una expresión, `if`/`else` y `while` (con direcciones)                                | ✓         |
| Q07 | `2147483648` y un flotante de 309 dígitos no caben: dos errores, fila nula                                                                     | ✓         |
| Q08 | Direcciones de globales, parámetros (antes que las locales), locales, temporales reiniciados en `main` y constantes repetidas (`2.5` y `2.50`) | ✓         |
| Q09 | `if` sin `else`, `if-else` y `while` con un `if` anidado: cada `GOTOF`/`GOTO` con su destino                                                   | ✓         |
| Q10 | Factorial recursivo con `return` anticipado, `f(5) + f(3)`, llamada anidada `f(g(1))` y función con valor como estatuto                        | ✓         |

## Casos de prueba de ejecución

- `ExecutionMemoryTest`: dirección → segmento, tipo y casilla; constantes cargadas en su dirección; casilla sin valor; cada llamada con sus propias locales y temporales (y los de `main` intactos al regresar); límite de llamadas anidadas.
- `VirtualMachineTest`, sobre `src/test/resources/vm/`: compila cada programa y lo ejecuta en la máquina virtual.
  - **Válidos:** la salida es igual al bloque `// salida:` del archivo, línea por línea (`//` sola es una línea vacía). Si el programa usa `read`, los datos están en el bloque `// entrada:`, uno por línea.
  - **Inválidos:** se detiene con el mensaje completo de la línea `// esperado:`, incluido el número de cuádruplo.

```
print("5! = ", _Fact_(5));      // en V05
// salida:
// 5! = 120
```

| ID  | Qué valida                                                                                                                         | Resultado |
| --- | ---------------------------------------------------------------------------------------------------------------------------------- | --------- |
| V01 | Precedencia, paréntesis, signo, `/` que siempre da `float` y promoción `float ← int`                                               | ✓         |
| V02 | `while` con acumulador, `if-else` anidado dentro de un ciclo, ciclo que no entra e `if` sin `else`                                 | ✓         |
| V03 | `read` de `int` y de `float` (un entero leído en un `float` se promueve)                                                           | ✓         |
| V04 | Funciones `void` y con valor, variable local, promoción en el argumento, global modificada, llamada anidada y dos llamadas en una expresión | ✓  |
| V05 | Factorial y Fibonacci recursivos, `return` anticipado en una función `void` recursiva                                              | ✓         |
| V06 | Varios elementos sin espacio automático, `float`, `bool` y las secuencias `\n`, `\t`, `\"`, `\\` y otra letra                 | ✓         |
| V07 | Factorial con ciclo en `main`, de 0! a 12!                                                                                         | ✓         |
| V08 | Factorial con ciclo dentro de una función (el ciclo y sus variables son locales)                                                   | ✓         |
| V09 | Factorial recursivo                                                                                                                | ✓         |
| V10 | Fibonacci con ciclo en `main`, de fib(0) a fib(15)                                                                                 | ✓         |
| V11 | Fibonacci con ciclo dentro de una función                                                                                          | ✓         |
| V12 | Fibonacci recursivo (dos llamadas en la misma expresión)                                                                           | ✓         |
| V13 | Contextos anidados: `_Uno_` → `_Dos_` → `_Tres_`; cada una conserva su parámetro y sus locales al regresar, el temporal del llamador sobrevive a la llamada y la función más interna modifica una global | ✓ |
| E01 | División entre cero                                                                                                                | ✓         |
| E02 | Variable global que nunca recibió valor                                                                                            | ✓         |
| E03 | `read` de un `int` que recibe `2.5`                                                                                                | ✓         |
| E04 | Recursión sin caso base: límite de llamadas anidadas                                                                               | ✓         |

Los programas V07–V13 también están en la carpeta `ejemplos/` de la raíz, sin los bloques de
prueba. Ahí las versiones de factorial y Fibonacci leen n con `read` en lugar de imprimir una
tabla fija, para probarlas con cualquier valor.

---

## Navegación

- Anterior: [← Máquina virtual](08_maquina_virtual.md)
- Siguiente: [Herramientas de IA →](10_herramientas_ia.md)
