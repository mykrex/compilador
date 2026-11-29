package com.babyduck;

import org.antlr.v4.runtime.CharStreams;
import com.babyduck.intermediate.QuadrupleQueue;
import com.babyduck.vm.RuntimeError;
import com.babyduck.vm.VirtualMachine;
import org.antlr.v4.runtime.Token;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

/**
 * Punto de entrada del compilador BabyDuck.
 *
 * Uso:
 *   java com.babyduck.Main programa.bd            analiza léxico + sintaxis + semántica, genera los cuádruplos
 *                                                 y, si no hay errores, los ejecuta en la máquina virtual
 *   java com.babyduck.Main programa.bd --tokens   además imprime la lista de tokens
 *
 * Si el programa es válido imprime el árbol sintáctico, el directorio de funciones, la fila de
 * cuádruplos y la tabla de constantes, y después lo ejecuta (sección "=== Ejecución ===").
 * Si no, imprime la lista de errores. Termina con código 1 si hubo errores de compilación o
 * de ejecución
 */
public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Uso: Main <archivo.bd> [--tokens]");
            System.exit(2);
        }
        String path = args[0];
        boolean showTokens = args.length > 1 && args[1].equals("--tokens");

        if (showTokens) {
            printTokens(path);
        }

        BabyDuckAnalyzer.Result result = BabyDuckAnalyzer.compile(CharStreams.fromFileName(path));

        if (result.isValid()) {
            System.out.println("Programa válido: " + path);
            System.out.println(result.tree().toStringTree(result.parser()));
            System.out.println();
            System.out.println("=== Directorio de funciones ===");
            System.out.println(result.directory());
            System.out.println();
            System.out.println("=== Cuádruplos ===");
            System.out.print(result.quadruples().format(QuadrupleQueue.Style.FULL));
            System.out.println();
            System.out.println("=== Tabla de constantes ===");
            System.out.print(result.constants());
            System.out.println();
            System.out.println("=== Ejecución ===");
            VirtualMachine vm = new VirtualMachine(result.quadruples(), result.constants(), result.directory(),
                    new BufferedReader(new InputStreamReader(System.in)), System.out);
            try {
                vm.run();
            } catch (RuntimeError e) {
                System.out.println();
                System.out.println(e.getMessage());
                System.exit(1);
            }
        } else {
            System.out.println("Se encontraron " + result.errors().size() + " error(es) en " + path + ":");
            result.errors().forEach(e -> System.out.println("  " + e));
            System.exit(1);
        }
    }

    /** Imprime cada token como: línea:columna  TIPO  'texto'. */
    private static void printTokens(String path) throws IOException {
        ErrorCollector lexErrors = new ErrorCollector();
        List<? extends Token> tokens = BabyDuckAnalyzer.tokenize(CharStreams.fromFileName(path), lexErrors);

        System.out.println("=== Tokens ===");
        for (Token t : tokens) {
            System.out.printf("%3d:%-3d  %-10s '%s'%n",
                    t.getLine(), t.getCharPositionInLine(),
                    BabyDuckAnalyzer.tokenName(t), t.getText());
        }
        System.out.println();
    }
}
