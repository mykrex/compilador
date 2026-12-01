# Guía de uso de BabyDuck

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
10. [Herramientas de IA](10_herramientas_ia.md)
11. **Guía de uso** (este capítulo)

---

> **Alcance de la guía.** Describe lo que hace el compilador: revisar el léxico, la sintaxis y la semántica de un programa, generar su código intermedio (cuádruplos con direcciones virtuales) y ejecutarlo en la máquina virtual.

Esta guía está pensada para alguien que quiere **escribir programas en BabyDuck**. Explica cómo se escribe un programa, qué reglas sigue el compilador, qué errores puede encontrar y cómo corregirlos. El porqué de cada regla está en los capítulos técnicos (por ejemplo, [Análisis Semántico](05_semantica.md)).

---

## ¿Qué es BabyDuck?

BabyDuck es un lenguaje de programación pequeño, imperativo y con tipos estáticos, pensado para aprender cómo funciona un compilador. Sus características principales:

- **Dos tipos de datos:** `int` y `float`. Las funciones también pueden ser `void`.
- **Variables globales y locales.** Las globales se declaran al inicio del programa; las locales, al inicio de cada función.
- **Funciones** con parámetros por valor, valor de retorno y recursión.
- **Estatutos:** asignación, `if`/`else`, `while`, `print`, `read`, llamada a función, `return` y bloques `[ ]`.
- **Expresiones** aritméticas (`+ - * /`) y relacionales (`> < == !=`).
- **Revisión estricta de tipos:** el compilador avisa antes de ejecutar si algo no tiene sentido.
- **Comentarios** de una línea con `//`.

El compilador está hecho en Java 25 con ANTLR 4.13.2. Los programas se guardan en archivos con extensión `.bd`.

---

## Cómo compilar y ejecutar un programa

### Desde IntelliJ

1. La primera vez, en la ventana **Maven** (derecha) → **Lifecycle** → doble clic en `compile`. Genera el lexer y el parser a partir de la gramática.
2. Abre `Main.java` y presiona el botón verde junto a `main`. Si no tiene configurado un programa, muestra `Uso: Main <archivo.bd> [--tokens]`.
3. En **Run → Edit Configurations… → Main** escribe en **Program arguments** la ruta del programa, por ejemplo `ejemplos/factorial_recursivo.bd`, y ejecuta de nuevo.

Si aparece `cannot find symbol: class BabyDuckParser`, haz el paso 1 y después **Sync All Maven Projects** en la ventana Maven.

### Desde la terminal

Requiere Maven. En la raíz del proyecto:

```bash
mvn -q compile
mvn -q dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes:$(cat cp.txt)" com.babyduck.Main ejemplos/factorial_recursivo.bd
```

En Windows (PowerShell), el separador del classpath es `;` y la ruta usa `\`:

```powershell
java -cp "target/classes;$(Get-Content cp.txt)" com.babyduck.Main ejemplos\factorial_recursivo.bd
```

### Opciones

| Comando                     | Qué hace                                                                                                   |
| --------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `Main programa.bd`          | Revisa el programa (léxico, sintaxis y semántica), muestra sus cuádruplos y, si no hay errores, lo ejecuta |
| `Main programa.bd --tokens` | Además, imprime la lista de tokens que encontró el analizador léxico                                       |

### Qué muestra el compilador

**Si el programa es correcto**, imprime `Programa válido`, el árbol sintáctico, el directorio de funciones (las variables con su dirección y, por función, su inicio, sus parámetros y cuánta memoria usa), la fila de cuádruplos y la tabla de constantes (ver [Código intermedio](#código-intermedio)). Después **ejecuta** el programa en la sección `=== Ejecución ===`: ahí aparece lo que imprime con `print`, y cada `read` espera un dato en la consola (en IntelliJ, en la ventana Run), uno por línea:

```text
Programa válido: ejemplos/factorial_recursivo.bd
(program program _FactorialRecursivo_ ; ...)

=== Directorio de funciones ===
Programa: _FactorialRecursivo_
Globales: [_K_:int@1000]
Segmento global: int 2, float 0, bool 0
Temporales de main: int 1, float 0, bool 0
_Fact_ -> int (regreso en 1001)
  inicio:      1
  params:      [_N_:int@3000]
  locales:     int 1, float 0, bool 0
  temporales:  int 3, float 0, bool 1

=== Cuádruplos ===
#   op       izq                                      der       res
0   GOTO     _                                        _         12
...

=== Tabla de constantes ===
...

=== Ejecución ===
Da un número entero (0 a 12):
5
5! = 120
```

El `5` de la penúltima línea es el dato que se escribió en la consola.

**Si tiene errores**, los lista con su fase, línea y columna, y termina con código de salida 1:

```text
Se encontraron 2 error(es) en programa.bd:
  [Error semántico] línea 5:4 -> la variable _Y_ no está declarada
  [Error semántico] línea 9:8 -> no se puede asignar float a _X_, que es int
```

El compilador revisa en tres fases. Si hay errores léxicos o sintácticos, **no** se hace la revisión semántica (primero hay que corregir la forma del programa). Dentro de cada fase se reportan todos los errores, en orden de línea. Si hay cualquier error, no se muestran cuádruplos ni se ejecuta el programa.

---

## Estructura de un programa

Todo programa sigue este orden fijo:

```
program _Nombre_;

var                                 // 1. variables globales (opcional)
    _A_, _B_ : int;
    _C_ : float;

int _Funcion_(_P_ : int) [          // 2. funciones (cero o más)
    var _L_ : int;                  //    variables locales (opcional)
    {
        // estatutos
    }
];

main {                              // 3. programa principal (obligatorio)
    // estatutos
}
end
```

El programa válido más pequeño:

```
program _Minimo_;
main { }
end
```

Reglas importantes:

- `program`, `main` y `end` son obligatorios.
- Las variables globales van **antes** de las funciones, y las funciones **antes** de `main`.
- `main` no tiene variables propias: usa las globales.
- Las funciones no se pueden anidar.

---

## Elementos léxicos

### Identificadores

Los nombres de variables, funciones y del programa siguen un formato especial: **empiezan y terminan con guion bajo, y el primer carácter después del guion bajo inicial es una letra mayúscula**.

```
_ [A-Z] [letras, dígitos o _]* _
```

| Válidos        | Inválidos  | Por qué                                      |
| -------------- | ---------- | -------------------------------------------- |
| `_X_`          | `_x_`      | Después del primer `_` debe ir una mayúscula |
| `_Contador_`   | `_X`       | Falta el `_` final                           |
| `_A1_b_`       | `_9A_`     | Empieza con un dígito                        |
| `_Suma_Total_` | `Contador` | Faltan los guiones bajos                     |

Gracias a este formato, un identificador nunca puede confundirse con una palabra reservada.

### Palabras reservadas

`program` `main` `end` `var` `int` `float` `void` `if` `else` `while` `do` `print` `read` `return`

### Constantes

| Tipo     | Ejemplos válidos      | Inválidos                                                |
| -------- | --------------------- | -------------------------------------------------------- |
| Entera   | `0`, `42`, `1000`     | Mayores que `2147483647` (no caben en un `int`)          |
| Flotante | `3.14`, `10.0`, `0.5` | `3.` y `.5` (debe haber dígitos a ambos lados del punto) |

**Números negativos.** Las constantes se escriben sin signo, pero el signo puede ir delante de cualquier valor: `-2`, `-_X_`, `-(_A_ + 1)`. Cuando el signo va pegado a un número, el compilador lo convierte directamente en la constante negativa (`-2`), así que el menor entero, `-2147483648`, es válido aunque `2147483648` solo no quepa en un `int`.

Una constante entera que no cabe en un `int`, o una flotante tan grande que no puede representarse, es un error: `la constante 2147483648 no cabe en int`.

### Letreros

Texto entre comillas dobles, por ejemplo `"Resultado: "`. Solo pueden usarse dentro de `print`. No pueden ocupar más de una línea. Se aceptan secuencias con diagonal invertida; al imprimir, la máquina virtual interpreta cuatro:

| Secuencia | Se imprime         |
| --------- | ------------------ |
| `\n`      | salto de línea     |
| `\t`      | tabulador          |
| `\"`      | comilla doble      |
| `\\`      | diagonal invertida |

Cualquier otro carácter después de `\` se imprime tal cual, sin la diagonal: `"\a"` imprime `a`.

En el código intermedio, el letrero se guarda tal como está escrito, con sus secuencias sin interpretar.

### Comentarios

`//` hasta el final de la línea. El compilador los ignora.

```
_X_ = 1;   // esto es un comentario
```

---

## Tipos de datos y conversiones

| Tipo    | Uso                                          |
| ------- | -------------------------------------------- |
| `int`   | Números enteros                              |
| `float` | Números con decimales                        |
| `void`  | Solo para funciones que no regresan un valor |

Las comparaciones (`_A_ < _B_`) producen un valor **booleano** que solo puede usarse como condición de `if` y `while`, o mostrarse con `print`. No existen variables booleanas.

### Reglas de conversión

| Situación                          | Resultado                          |
| ---------------------------------- | ---------------------------------- |
| `int` con `int` en `+ - *`         | `int`                              |
| Cualquier operación con un `float` | `float`                            |
| Cualquier división `/`             | `float`, siempre: `7 / 2` da `3.5` |
| Guardar un `int` en un `float`     | Permitido: `_F_ = 2;`              |
| Guardar un `float` en un `int`     | **Error**: `_I_ = 2.5;` no compila |

**Consecuencia importante:** como toda división da `float`, **el resultado de una división no se puede guardar en un `int`**. No existe división entera ni conversión explícita de tipos.

```
var _I_ : int;
    _F_ : float;
...
_F_ = 7 / 2;      // correcto: _F_ vale 3.5
_I_ = 7 / 2;      // error: no se puede asignar float a _I_, que es int
```

Las mismas reglas aplican al pasar argumentos a una función y al regresar un valor con `return`.

---

## Variables

### Declaración

```
var _A_, _B_ : int;
    _Promedio_ : float;
```

Después de `var` van una o más líneas de la forma `nombres : tipo;`. Varias variables del mismo tipo se separan con comas.

### Alcance

| Dónde se declara                   | Dónde se puede usar                               |
| ---------------------------------- | ------------------------------------------------- |
| Al inicio del programa (globales)  | En todo el programa: `main` y todas las funciones |
| Al inicio de una función (locales) | Solo dentro de esa función                        |
| Como parámetro                     | Solo dentro de esa función, igual que una local   |

### Reglas de nombres

- Un nombre no puede declararse dos veces en el mismo alcance.
- **Una variable local o un parámetro no puede llamarse igual que una variable global.**
- **El programa, las funciones y las variables globales no pueden compartir nombre.** Por ejemplo, no puede haber una variable `_Calc_` y una función `_Calc_`.
- Dos funciones distintas **sí** pueden tener variables locales con el mismo nombre (por ejemplo, `_I_` en ambas).
- Toda variable debe declararse antes de usarse.

---

## Expresiones y operadores

### Precedencia

| De mayor a menor | Operadores                |
| ---------------- | ------------------------- |
| 1                | `( )`                     |
| 2                | `+ -` como signo (`-_X_`) |
| 3                | `* /`                     |
| 4                | `+ -`                     |
| 5                | `> < == !=`               |

Los operadores del mismo nivel se evalúan de izquierda a derecha: `10 - 4 - 3` es `(10 - 4) - 3 = 3`.

### Reglas de las expresiones

- **Solo un operador relacional por expresión.** `_A_ < _B_ < _C_` es un error de sintaxis.
- **No existen `>=`, `<=`, `and`, `or` ni `!`.** Para "mayor o igual", usa la comparación contraria y pon tu código en el `else`: `if (_A_ < _B_) { ... } else { /* aquí _A_ >= _B_ */ };`. Para "y", anida dos `if`.
- **Un solo signo por factor.** `--_X_` es inválido; `_A_ - -2` y `-(_A_ + _B_)` son válidos.
- **El resultado de una comparación no se usa en aritmética.** `(_A_ < _B_) + 1` es un error.
- Las llamadas a funciones que regresan un valor pueden usarse dentro de expresiones: `_X_ = _Doble_(3) + 1;`.

---

## Estatutos

Todos los estatutos terminan con `;`.

| Estatuto           | Forma                             | Ejemplo                                        |
| ------------------ | --------------------------------- | ---------------------------------------------- |
| Asignación         | `_Var_ = expresión;`              | `_X_ = _A_ * 2 + 1;`                           |
| Condición          | `if (cond) { ... };`              | `if (_X_ > 0) { print("positivo"); };`         |
| Condición con else | `if (cond) { ... } else { ... };` | `if (_X_ > 0) { _S_ = 1; } else { _S_ = 0; };` |
| Ciclo              | `while (cond) do { ... };`        | `while (_I_ < 10) do { _I_ = _I_ + 1; };`      |
| Impresión          | `print(elemento, elemento, ...);` | `print("total: ", _T_);`                       |
| Lectura            | `read(_Var_);`                    | `read(_N_);`                                   |
| Llamada            | `_Funcion_(argumentos);`          | `_Muestra_(_X_);`                              |
| Retorno            | `return expresión;` o `return;`   | `return _A_ + _B_;`                            |
| Bloque             | `[ estatutos ]`                   | `[ _A_ = 1; _B_ = 2; ]`                        |

Detalles:

- `if` y `while` **siempre** llevan llaves `{ }`, aunque tengan un solo estatuto, y **terminan con `;`** después de la última llave.
- `while` lleva la palabra `do` antes de las llaves.
- La condición de `if` y `while` debe ser una **comparación**: `if (_X_)` es un error.
- `print` acepta expresiones y letreros mezclados, separados por comas. Una comparación se muestra como `true` o `false`.
- **Cada `print` termina su línea**: `print("a"); print("b");` muestra `a` y `b` en líneas distintas.
- **`print` no agrega espacios entre elementos**: si quieres separarlos, inclúyelos en los letreros, por ejemplo `print("total: ", _T_);`.
- `read` lee **una** variable; para leer varias, usa varios `read`.
- `=` no se encadena: `_A_ = _B_ = 1;` es un error de sintaxis.

---

## Funciones

### Declaración

```
tipo _Nombre_(_Param1_ : tipo, _Param2_ : tipo) [
    var _Local_ : tipo;          // opcional
    {
        // estatutos
    }
];
```

- `tipo` es `int`, `float` o `void`.
- Los parámetros **no** llevan `var`. Si no hay parámetros: `_F_()`.
- El cuerpo va entre `[ ]` y termina con `];`.

### Reglas

| Regla                                                                                             | Ejemplo de error                                      |
| ------------------------------------------------------------------------------------------------- | ----------------------------------------------------- |
| Una función solo puede llamar a funciones declaradas **arriba** de ella, o a sí misma (recursión) | `_A_` llama a `_B_`, pero `_B_` está declarada debajo |
| El número de argumentos debe coincidir con el de parámetros                                       | `_Suma_(1)` cuando `_Suma_` pide dos                  |
| Cada argumento debe poder guardarse en su parámetro                                               | Pasar `2.5` a un parámetro `int`                      |
| Una función `void` no puede usarse dentro de una expresión                                        | `_X_ = _Imprime_() + 1;`                              |
| Una función `int` o `float` debe regresar un valor **en todos los caminos**                       | `if` con `return` pero sin `else`                     |
| Una función `void` no puede regresar un valor                                                     | `return 1;` en una función `void`                     |
| Una función `int` o `float` no puede usar `return;` sin valor                                     | `return;` en una función `int`                        |
| `return` no puede usarse en `main`                                                                | —                                                     |
| No puede haber estatutos después de un `return` en el mismo bloque                                | `return 1; print("fin");`                             |

Una función que regresa un valor **sí** puede llamarse como estatuto (`_Fact_(5);`); el valor simplemente se descarta. Una función `void` puede usar `return;` para terminar antes.

### ¿Cuándo regresa una función "en todos los caminos"?

```
if (_X_ > 0) { return 1; };                         // error: si _X_ <= 0 no regresa nada
if (_X_ > 0) { return 1; } else { return 0; };      // correcto
if (_X_ > 0) { return 1; };  return 0;              // correcto
while (_X_ > 0) do { return 1; };                   // error: el ciclo podría no ejecutarse
```

El compilador no evalúa las condiciones: un `while` siempre se considera un ciclo que podría no ejecutarse. Si una función termina con un ciclo, agrega un `return` después de él.

---

## Resumen de restricciones

| Restricción                                             | Alternativa                                                |
| ------------------------------------------------------- | ---------------------------------------------------------- |
| Solo `int` y `float`                                    | —                                                          |
| No hay división entera                                  | Guarda el resultado de `/` en un `float`                   |
| No se puede guardar un `float` en un `int`              | Declara la variable como `float`                           |
| No hay variables booleanas                              | Usa la comparación directamente en `if`, `while` o `print` |
| No existen `>=`, `<=`, `and`, `or`                      | Combina `if`/`else` o invierte la comparación              |
| Un solo relacional por expresión                        | Divide la condición en varios `if` anidados                |
| `if` y `while` siempre con `{ }` y `;` final            | —                                                          |
| `main` no tiene variables propias                       | Declara variables globales                                 |
| Las funciones se llaman solo si están declaradas arriba | Ordena las funciones; no hay recursión mutua               |
| Nombres únicos entre programa, funciones y globales     | Usa nombres descriptivos y distintos                       |
| Las locales no pueden llamarse como una global          | —                                                          |
| `read` lee una sola variable                            | Usa varios `read`                                          |
| `print` no separa los elementos con espacios            | Incluye los espacios en los letreros                       |
| Letreros solo en `print`                                | —                                                          |

---

## Buenas prácticas y recomendaciones

**Nombres**

- Usa nombres descriptivos: `_Total_`, `_Contador_`, `_Promedio_` en lugar de `_A_`, `_B_`.
- Nombra las funciones con un verbo: `_Calcula_Promedio_`, `_Imprime_Tabla_`, `_Es_Primo_`.
- Nombra las variables con un sustantivo: `_Suma_`, `_Edad_`, `_Resultado_`.
- No reutilices nombres entre funciones y variables; el compilador lo prohíbe, y además dificulta la lectura.
- Para contadores de ciclos, un nombre corto como `_I_` está bien, porque cada función puede tener el suyo.

**Tipos**

- Si un valor puede tener decimales (cualquier división o cualquier cálculo con un `float`), declara la variable como `float`.
- Declara como `int` solo lo que siempre es entero: contadores, índices, cantidades.

**Funciones**

- Declara las funciones auxiliares antes que las funciones que las usan.
- En funciones con valor, asegúrate de que cada rama de un `if` termine con `return`, o pon un `return` al final.
- No escribas estatutos después de un `return`: nunca se ejecutarán.

**Organización**

- Usa comentarios `//` para explicar qué hace cada función.
- Corrige los errores en el orden en que aparecen: un error de sintaxis puede ocultar los semánticos.

---

## Errores comunes y cómo corregirlos

Los errores léxicos y sintácticos los genera ANTLR y aparecen en inglés. Los semánticos aparecen en español.

### Errores léxicos (caracteres o palabras que no existen en el lenguaje)

| Mensaje                                     | Causa típica                          | Corrección                                  |
| ------------------------------------------- | ------------------------------------- | ------------------------------------------- |
| `token recognition error at: '_x'`          | Identificador en minúscula (`_x_`)    | Usa mayúscula después del primer `_`: `_X_` |
| `token recognition error at: '.'`           | Flotante incompleto (`3.`)            | Escribe dígitos después del punto: `3.0`    |
| `token recognition error at: '"hola); }\n'` | Letrero sin comilla de cierre         | Cierra el letrero: `"hola"`                 |
| `token recognition error at: '@'`           | Carácter que no pertenece al lenguaje | Elimínalo                                   |

### Errores sintácticos (la forma del programa es incorrecta)

| Mensaje (ejemplo)                              | Causa típica                                          | Corrección                         |
| ---------------------------------------------- | ----------------------------------------------------- | ---------------------------------- |
| `missing ';' at 'print'`                       | Falta `;` al final del estatuto anterior              | Agrega `;`                         |
| `mismatched input '}' expecting {'else', ';'}` | Falta `;` después de la llave final de un `if`        | `if (...) { ... };`                |
| `missing 'do' at '{'`                          | `while` sin `do`                                      | `while (...) do { ... };`          |
| `missing ')' at ';'`                           | Paréntesis sin cerrar                                 | Revisa que cada `(` tenga su `)`   |
| `mismatched input '<' expecting {...}`         | Dos relacionales en una expresión (`_A_ < _B_ < _C_`) | Usa dos condiciones separadas      |
| `extraneous input '-' expecting {...}`         | Dos signos seguidos (`--1`)                           | Usa paréntesis: `-(-1)`            |
| `mismatched input '=' expecting {...}`         | Asignación encadenada (`_A_ = _B_ = 1`)               | Usa dos asignaciones               |
| `extraneous input 'var' expecting {...}`       | Variables globales declaradas después de una función  | Mueve `var` antes de las funciones |
| `missing 'end' at '<EOF>'`                     | Falta `end` al final                                  | Agrega `end` después de `main { }` |

### Errores semánticos (el programa tiene la forma correcta pero no tiene sentido)

| Mensaje                                                              | Causa                                                                                | Corrección                                         |
| -------------------------------------------------------------------- | ------------------------------------------------------------------------------------ | -------------------------------------------------- |
| `la variable _A_ ya fue declarada`                                   | La misma variable global se declaró dos veces                                        | Elimina o renombra una                             |
| `_X_ ya fue declarado en la función _F_`                             | Parámetro o local repetidos                                                          | Renombra uno                                       |
| `_X_ ya se usa como variable global`                                 | Local o parámetro con el nombre de una global, o función con el nombre de una global | Elige otro nombre                                  |
| `_X_ ya se usa como nombre del programa`                             | Variable o función con el nombre del programa                                        | Elige otro nombre                                  |
| `la función _F_ ya fue declarada`                                    | Dos funciones con el mismo nombre                                                    | Renombra una                                       |
| `la variable _X_ no está declarada`                                  | Se usa una variable sin declararla                                                   | Declárala en `var`                                 |
| `la función _G_ no está declarada`                                   | Función inexistente o declarada más abajo                                            | Declárala o muévela arriba                         |
| `_F_ es una función, no una variable`                                | Falta `( )` al usar una función                                                      | `_F_(...)`                                         |
| `_X_ es una variable, no una función`                                | Se puso `( )` a una variable                                                         | Quita los paréntesis                               |
| `_Suma_ espera 2 argumentos, recibió 1`                              | Número incorrecto de argumentos                                                      | Pasa todos los argumentos                          |
| `argumento 1 de _F_: no se puede pasar float a int`                  | Argumento de tipo incompatible                                                       | Cambia el tipo del parámetro o del argumento       |
| `la función _F_ es void y no devuelve un valor`                      | Función `void` dentro de una expresión                                               | Llámala como estatuto: `_F_();`                    |
| `no se puede asignar float a _X_, que es int`                        | `float` guardado en `int` (por ejemplo, una división)                                | Declara `_X_` como `float`                         |
| `no se puede aplicar + entre bool e int`                             | Una comparación usada en aritmética                                                  | Usa la comparación solo en `if`/`while`/`print`    |
| `no se puede aplicar el signo - a bool`                              | Signo aplicado a una comparación                                                     | Quita el signo                                     |
| `la constante 2147483648 no cabe en int`                             | Entero mayor que `2147483647` (o menor que `-2147483648`)                            | Usa un número dentro del rango o un `float`        |
| `la condición del if debe ser una comparación (bool), se obtuvo int` | `if (_X_)`                                                                           | `if (_X_ != 0)`                                    |
| `return solo puede usarse dentro de una función`                     | `return` en `main`                                                                   | Quítalo                                            |
| `la función _F_ es void, no puede regresar un valor`                 | `return valor;` en función `void`                                                    | Usa `return;` o cambia el tipo de la función       |
| `la función _F_ debe regresar un valor int`                          | `return;` en función con valor                                                       | `return valor;`                                    |
| `la función _F_ regresa int, no puede regresar float`                | El valor de `return` no cabe en el tipo de la función                                | Cambia el tipo de la función a `float`             |
| `la función _F_ no regresa un valor en todos los caminos`            | Algún camino termina sin `return`                                                    | Agrega `else` con `return`, o un `return` al final |
| `código inalcanzable: hay un return antes de este estatuto`          | Estatutos después de un `return`                                                     | Muévelos antes del `return` o elimínalos           |

### Errores de ejecución (el programa compila pero falla al ejecutarse)

Detienen el programa con el número del cuádruplo donde ocurrieron, por ejemplo `Error de ejecución en el cuádruplo 3: división entre cero`, y terminan con código de salida 1. Lo que se imprimió antes del error se conserva.

| Mensaje                                           | Causa                                                               | Corrección                                                     |
| ------------------------------------------------- | ------------------------------------------------------------------- | -------------------------------------------------------------- |
| `división entre cero`                             | El divisor vale 0                                                   | Revisa el divisor con un `if` antes de dividir                 |
| `la dirección 1001 no tiene valor`                | Se usa una variable antes de asignarle un valor                     | Asígnale un valor (o léelo con `read`) antes de usarla         |
| `se esperaba un int y se leyó "2.5"`              | El dato escrito en la consola no corresponde al tipo de la variable | Escribe un entero para `int`; un número para `float`           |
| `no hay más datos de entrada`                     | Un `read` no recibió dato                                           | Escribe un dato por cada `read`                                |
| `el int "99999999999" está fuera de rango`        | El entero leído no cabe en `int`                                    | Usa un número entre `-2147483648` y `2147483647`               |
| `se excedió el límite de 10000 llamadas anidadas` | Recursión sin caso base (o demasiado profunda)                      | Revisa que la función tenga un caso que no se llame a sí misma |

---

## Ejemplos de programas válidos

Todos estos programas pasan las tres fases del compilador. Debajo de cada uno está lo que imprime al ejecutarse.

### Factorial recursivo

```
// Factorial recursivo
program _Factorial_;
var _N_, _R_ : int;

int _Fact_(_K_ : int) [
    {
        if (_K_ < 2) {
            return 1;
        } else {
            return _K_ * _Fact_(_K_ - 1);
        };
    }
];

main {
    read(_N_);
    _R_ = _Fact_(_N_);
    print("factorial de ", _N_, " = ", _R_);
}
end
```

Con la entrada `5` imprime `factorial de 5 = 120`.

### Fibonacci iterativo

```
// Fibonacci iterativo
program _Fibonacci_;
var _N_, _A_, _B_, _T_, _I_ : int;

main {
    read(_N_);
    _A_ = 0;
    _B_ = 1;
    _I_ = 0;
    while (_I_ < _N_) do {
        _T_ = _A_ + _B_;
        _A_ = _B_;
        _B_ = _T_;
        _I_ = _I_ + 1;
    };
    print("fib(", _N_, ") = ", _A_);
}
end
```

Con la entrada `10` imprime `fib(10) = 55`.

### Promedio con `float`, función `void` y bloque

```
// Promedio con float, función void y comparación en print
program _Promedio_;
var _Suma_, _Cuenta_ : int;
    _Prom_ : float;

void _Reporta_(_Valor_ : float) [
    {
        if (_Valor_ < 0) {
            print("valor negativo");
            return;
        };
        print("promedio: ", _Valor_);
    }
];

float _Divide_(_A_ : int, _B_ : int) [
    {
        return _A_ / _B_;
    }
];

main {
    _Suma_ = 17;
    _Cuenta_ = 4;
    _Prom_ = _Divide_(_Suma_, _Cuenta_);
    _Reporta_(_Prom_);
    print("¿mayor que 4? ", _Prom_ > 4);
    [
        _Prom_ = -_Prom_ * 2;
        _Reporta_(_Prom_);
    ]
}
end
```

Imprime:

```text
promedio: 4.25
¿mayor que 4? true
valor negativo
```

Este ejemplo muestra:

- Un `int` pasado a un parámetro `float`.
- Una división guardada en un `float`.
- Un `return;` en una función `void`.
- Una comparación dentro de `print`.
- Un signo unario.
- Un bloque `[ ]`.

---

## Código intermedio

Cuando el programa no tiene errores, el compilador muestra, después del directorio de funciones, la **fila de cuádruplos**: las instrucciones que ejecuta la máquina virtual. Cada renglón es `(operador, izquierdo, derecho, resultado)` y cada operando aparece como `dirección(nombre)`; los `t1`, `t2`… son resultados intermedios que crea el compilador y `_` indica un campo vacío. El cuádruplo 0 siempre salta al inicio de `main`. Al final aparece la tabla de constantes (cada valor distinto, con su dirección).

Con `var _A_, _B_, _C_, _X_ : int;`:

```text
_X_ = (_A_ + _B_) * -_C_;
print("x = ", _X_);

=== Cuádruplos ===
#  op       izq            der        res
0  GOTO     _              _          1
1  +        1000(_A_)      1001(_B_)  5000(t1)
2  UMINUS   1002(_C_)      _          5001(t2)
3  *        5000(t1)       5001(t2)   5002(t3)
4  =        5002(t3)       _          1003(_X_)
5  PRINT    10000("x = ")  _          _
6  PRINT    1003(_X_)      _          _
7  PRINTLN  _              _          _
8  END      _              _          _

=== Tabla de constantes ===
10000  string  "x = "
```

Los `if` y `while` generan saltos (`GOTOF` si la condición es falsa, `GOTO` incondicional) y las llamadas generan `ERA`, `PARAM` y `GOSUB`; el detalle está en [Código intermedio](06_codigo_intermedio.md), la distribución de direcciones en [Memoria virtual](07_memoria_virtual.md) y cómo se ejecutan en [Máquina virtual](08_maquina_virtual.md).

---

## Referencia rápida

```
program _Nombre_;
var _A_, _B_ : int;   _F_ : float;

int _Fn_(_P_ : int, _Q_ : float) [
    var _L_ : int;
    {
        _L_ = _P_ * 2;
        if (_L_ > 10) { return _L_; } else { return 0; };
    }
];

void _Proc_() [ { print("hola"); } ];

main {
    _A_ = 1;
    _F_ = _A_ / 2;                       // la división siempre es float
    while (_A_ < 5) do { _A_ = _A_ + 1; };
    if (_A_ == 5) { print("listo"); };
    _B_ = _Fn_(_A_, _F_);
    _Proc_();
    read(_B_);
    print("A = ", _A_, ", B = ", _B_);
    [ _A_ = 0; _B_ = 0; ]
}
end
```

| Elemento      | Forma                                    |
| ------------- | ---------------------------------------- |
| Identificador | `_Mayúscula..._`                         |
| Comentario    | `// texto`                               |
| Tipos         | `int`, `float`, `void` (solo funciones)  |
| Aritméticos   | `+ - * /` (`/` siempre da `float`)       |
| Relacionales  | `> < == !=` (uno por expresión)          |
| `if`          | `if (cond) { } else { };`                |
| `while`       | `while (cond) do { };`                   |
| Función       | `tipo _F_(_P_ : tipo) [ var ...; { } ];` |

---

## Navegación

- Anterior: [← Herramientas de IA](10_herramientas_ia.md)
