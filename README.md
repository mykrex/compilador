# Compilador BabyDuck

Compilador del lenguaje **BabyDuck**, hecho en Java 25 con ANTLR 4.13.2. Revisa un programa
`.bd` (léxico, sintaxis y semántica), genera sus cuádruplos con direcciones virtuales y, si no hay
errores, lo ejecuta en una máquina virtual.

**Maria Quetzalli Ramirez Martinez** · **A01753959**

La documentación completa está en [`docs/`](docs/01_overview.md).

---

## 1. Qué instalar

Funciona en Windows, macOS y Linux.

| Programa                                  | Para qué                                                   |
| ----------------------------------------- | ---------------------------------------------------------- |
| **JDK 25** (por ejemplo, Temurin 25)      | Compilar y ejecutar el proyecto (obligatorio)              |
| **IntelliJ IDEA** (Community es gratuita) | Recomendado: trae Maven integrado y puede descargar el JDK |
| **Maven 3.9+**                            | Solo si no se usa IntelliJ (terminal u otro IDE con Maven) |

No hace falta instalar ANTLR ni JUnit: la primera vez que compila, Maven los descarga (se necesita
internet) y genera el Scanner y el Parser a partir de la gramática.

Para revisar la versión de Java en una terminal: `java -version` debe decir `25`.

## 2. Abrir el proyecto en IntelliJ

1. Descomprime el zip en cualquier carpeta. La carpeta que tiene `pom.xml` es la **raíz del proyecto**.
2. **File → Open…**, elige esa carpeta y espera a que termine de cargar Maven (barra inferior).
3. Si no hay JDK 25: **File → Project Structure → Project → SDK → Download JDK**, versión 25.

## 3. Compilar y correr las pruebas

**En IntelliJ** (ventana **Maven**, a la derecha → **Lifecycle**):

1. Doble clic en `compile`. Genera el lexer y el parser a partir de `BabyDuck.g4` y compila.
2. Doble clic en `test`. Debe terminar con `Tests run: 146, Failures: 0, Errors: 0`.

Si al ejecutar `Main` aparece `cannot find symbol: class BabyDuckParser`, falta el paso 1. Haz
`compile` y después presiona **Sync All Maven Projects** (flechas circulares en la ventana Maven).

**En la terminal** (requiere Maven), desde la raíz del proyecto:

```bash
mvn compile
mvn test
```

## 4. Ejecutar un programa

**En IntelliJ:**

1. Abre `src/main/java/com/babyduck/Main.java` y presiona el botón verde junto a `main`.
   Si no tiene configurado un programa, muestra `Uso: Main <archivo.bd> [--tokens]`.
2. En **Run → Edit Configurations… → Main**, escribe en **Program arguments** la ruta del programa,
   por ejemplo `ejemplos/factorial_recursivo.bd`.
3. Ejecuta de nuevo. Si el programa usa `read`, escribe el dato en la ventana **Run** y presiona Enter.

Para probar otro programa, cambia la ruta en **Program arguments** (por ejemplo `ejemplos/fibonacci_funcion.bd`).

**En la terminal** (requiere Maven), desde la raíz del proyecto:

```bash
mvn -q compile
mvn -q dependency:build-classpath -Dmdep.outputFile=cp.txt
```

Mac y Linux:

```bash
java -cp "target/classes:$(cat cp.txt)" com.babyduck.Main ejemplos/factorial_recursivo.bd
```

Windows (PowerShell):

```powershell
java -cp "target/classes;$(Get-Content cp.txt)" com.babyduck.Main ejemplos\factorial_recursivo.bd
```

Para otro programa, cambia la ruta del archivo. Para ver además la lista de tokens, agrega
`--tokens` después del archivo.

### Qué se ve

Si el programa es correcto, se imprime `Programa válido`, el árbol sintáctico, el directorio de
funciones, los cuádruplos y la tabla de constantes. Al final, en `=== Ejecución ===`, aparece lo que
imprime el programa. Con `ejemplos/factorial_recursivo.bd`, escribiendo `5`:

```text
=== Ejecución ===
Da un número entero (0 a 12):
5
5! = 120
```

Si el programa tiene errores, se listan con su fase, línea y columna, y no se ejecuta:

```text
Se encontraron 1 error(es) en programa.bd:
  [Error semántico] línea 5:4 -> la variable _Y_ no está declarada
```

## 5. Programas de ejemplo (`ejemplos/`)

| Archivo                  | Qué hace                                                                              | Entrada     |
| ------------------------ | ------------------------------------------------------------------------------------- | ----------- |
| `factorial_main.bd`      | Factorial con un ciclo en `main`                                                      | n de 0 a 12 |
| `factorial_funcion.bd`   | Factorial con un ciclo dentro de una función                                          | n de 0 a 12 |
| `factorial_recursivo.bd` | Factorial con una función recursiva                                                   | n de 0 a 12 |
| `fibonacci_main.bd`      | Fibonacci con un ciclo en `main`                                                      | n de 0 a 46 |
| `fibonacci_funcion.bd`   | Fibonacci con un ciclo dentro de una función                                          | n de 0 a 46 |
| `fibonacci_recursivo.bd` | Fibonacci con una función recursiva                                                   | n de 0 a 25 |
| `contextos_anidados.bd`  | Una función llama a otra, que llama a otra; cada una conserva sus locales al regresar | ninguna     |

Los límites de n evitan que el resultado se salga del rango de `int` (y, en Fibonacci recursivo,
que tarde demasiado).

## 6. Dónde está cada cosa

| Ruta                                       | Contenido                                                                                                        |
| ------------------------------------------ | ---------------------------------------------------------------------------------------------------------------- |
| `src/main/antlr4/com/babyduck/BabyDuck.g4` | Gramática (tokens y reglas)                                                                                      |
| `src/main/java/com/babyduck/`              | Compilador: `Main`, análisis semántico, `semantic/`, `intermediate/`, `vm/`                                      |
| `src/test/`                                | Pruebas JUnit y programas `.bd` de prueba por fase                                                               |
| `ejemplos/`                                | Programas listos para ejecutar                                                                                   |
| `docs/`                                    | Documentación por capítulo; la [guía de uso](docs/11_guia_de_uso.md) explica cómo escribir programas en BabyDuck |
