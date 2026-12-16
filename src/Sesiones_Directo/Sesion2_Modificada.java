package Sesiones_Directo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * =====================================================================
 *  Sesion2_Modificada - Procesos e hilos en Java
 * =====================================================================
 *
 *  QUÉ HACE ESTE PROGRAMA
 *  ----------------------
 *  Un proceso PADRE crea dos procesos HIJOS (H1 y H2). Cada hijo, a su
 *  vez, crea dos HILOS (A y B) que trabajan al mismo tiempo. Al final,
 *  cada hijo muestra un resultado y el padre espera a que terminen.
 *
 *      PADRE
 *       |-- H1 (proceso) --> hilos H1-A y H1-B
 *       |-- H2 (proceso) --> hilos H2-A y H2-B
 *
 *
 *  CONCEPTOS BÁSICOS
 *  -----------------
 *  - PROCESO: un programa en ejecución. Cada uno tiene su propio número
 *    de identificación (PID) y su propia memoria. Un proceso NO puede
 *    ver la memoria de otro. Es como si fueran casas distintas.
 *
 *  - HILO: una línea de trabajo DENTRO de un proceso. Los hilos de un
 *    mismo proceso comparten la memoria, como personas que viven en la
 *    misma casa y usan la misma cocina.
 *
 *
 *  CÓMO FUNCIONA, PASO A PASO
 *  --------------------------
 *  1. Ejecutamos el programa sin argumentos: ese proceso es el PADRE.
 *
 *  2. El padre usa prepararHijo() para construir un comando como este:
 *         java -cp <classpath> Sesiones_Directo.Sesion2_Modificada hijo H1
 *     Es decir: se vuelve a lanzar ESTE MISMO programa, pero ahora con
 *     los argumentos "hijo" y una etiqueta ("H1" o "H2").
 *     - java.home     -> usa la misma instalación de Java que el padre.
 *     - os.name       -> elige "java.exe" en Windows o "java" en Linux.
 *     - java.class.path -> le dice al hijo dónde están las clases.
 *
 *  3. ProcessBuilder.start() lanza cada hijo. inheritIO() hace que lo que
 *     imprima el hijo salga en nuestra misma consola.
 *
 *  4. Cada hijo arranca por main(), igual que el padre. Por eso main()
 *     empieza con un "if" que mira los argumentos:
 *     - Si args[0] es "hijo" -> soy un HIJO: llamo a ejecutarHijo() con
 *       mi etiqueta y termino con "return".
 *     - Si no hay argumentos  -> soy el PADRE: sigo con su código.
 *     IMPORTANTE: sin ese "if", cada hijo se creería padre y lanzaría
 *     dos hijos más, y así sin fin (2, 4, 8, 16... procesos).
 *
 *  5. En ejecutarHijo() el hijo crea los hilos A y B:
 *     - new Thread(...) solo CREA el hilo; todavía no hace nada.
 *     - start() lo ARRANCA. A y B trabajan a la vez.
 *     - join() hace que el hijo ESPERE a que cada hilo termine.
 *
 *  6. Cada hilo ejecuta tarea(): imprime su nombre y su PID, duerme
 *     10 segundos (Thread.sleep) y escribe un número en el array
 *     "resultados". A escribe en la posición 0 y B en la posición 1,
 *     así no se pisan. El sleep no hace trabajo real: solo da tiempo
 *     para observar los procesos mientras están vivos.
 *
 *  7. Tras los join(), el hijo suma las dos posiciones del array
 *     (10 + 20 = 30) y lo muestra.
 *
 *  8. El padre espera a cada hijo con waitFor(), que devuelve el código
 *     de salida (0 = terminó bien).
 *     Se usan DOS bucles a propósito: el primero lanza a los dos hijos
 *     y el segundo los espera. Así los hijos trabajan en paralelo y todo
 *     tarda unos 10 segundos. Si se esperara dentro del primer bucle,
 *     irían uno detrás de otro y tardaría unos 20.
 *
 *
 *  QUÉ OBSERVAR AL EJECUTARLO
 *  --------------------------
 *  - H1 y H2 tienen PIDs DISTINTOS: son procesos diferentes.
 *  - H1-A y H1-B tienen el MISMO PID: son hilos del mismo proceso.
 *  - Cada hijo muestra su propia suma (30): cada proceso tiene su propio
 *    array; los procesos no comparten memoria entre sí.
 *  - El orden de las líneas puede cambiar en cada ejecución, porque es el
 *    sistema operativo quien decide qué proceso o hilo va primero.
 *  - Durante esos 10 segundos, en una terminal:  pgrep -af Sesion2
 *    debe mostrar 3 procesos: el padre y los dos hijos.
 * =====================================================================
 */
public class Sesion2_Modificada {
    public static void main(String[] args) throws IOException, InterruptedException {
        // CAMBIO 1: ¿soy padre o hijo?
        // El padre lanza a cada hijo con: ... Sesion2_Modificada hijo H1
        // Así que en un hijo: args[0] = "hijo" y args[1] = "H1" (o "H2")
        if (args.length >= 2 && "hijo".equals(args[0])) {
            ejecutarHijo(args[1]);
            return; // El hijo termina aquí y NO sigue con el código del padre
        }

        // A partir de aquí solo llega el PADRE
        Process[] hijos = new Process[2];

        System.out.println("PADRE PID = " + ProcessHandle.current().pid());

        // Primer bucle: LANZAR a los dos hijos (sin esperar)
        for (int i = 0; i < hijos.length; i++) {
            hijos[i] = prepararHijo("H" + (i + 1)).inheritIO().start();
            System.out.println("CREADO H" + (i + 1) + " con PID = " + hijos[i].pid());
        }

        // CAMBIO 2: el padre ya NO llama a ejecutarHijo("H1").
        // En su lugar, ESPERA a que terminen sus dos hijos.
        for (int i = 0; i < hijos.length; i++) {
            int codigo = hijos[i].waitFor();
            System.out.println("H" + (i + 1) + " TERMINADO, codigo = " + codigo);
        }

        System.out.println("PADRE termina");
    }

    // Lo que hace cada proceso hijo: crear dos hilos
    static void ejecutarHijo(String etiqueta) throws InterruptedException {
        System.out.println(etiqueta + " arranca con PID = " + ProcessHandle.current().pid());

        int[] resultados = new int[2];

        // Creo los hilos (todavía no se ejecutan)
        Thread a = new Thread(() -> tarea(resultados, 0, 10, etiqueta), etiqueta + "-A");
        Thread b = new Thread(() -> tarea(resultados, 1, 20, etiqueta), etiqueta + "-B");

        // Inicio los hilos
        a.start();
        b.start();

        // El hilo principal del hijo espera a que terminen los dos hilos
        a.join();
        b.join();

        // CAMBIO 3: mostramos el resultado de la memoria compartida
        System.out.println(etiqueta + " suma compartida = " + (resultados[0] + resultados[1]));
    }

    // Lo que hace cada hilo
    static void tarea(int[] resultados, int posicion, int valor, String etiqueta) {
        System.out.println(etiqueta + " hilo = " + Thread.currentThread().getName()
                + " PID = " + ProcessHandle.current().pid());

        try {
            Thread.sleep(10_000);
            resultados[posicion] = valor;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(etiqueta + " interrumpido.");
        }
    }

    // Construye: java -cp <classpath> Sesiones_Directo.Sesion2_Modificada hijo H1
    static ProcessBuilder prepararHijo(String... argumentos) {
        String ejecutable = Path.of(
                System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java"
        ).toString();

        List<String> orden = new ArrayList<>();

        orden.add(ejecutable);
        orden.add("-cp");
        // CAMBIO 4a: faltaba el classpath del padre
        orden.add(System.getProperty("java.class.path"));
        // CAMBIO 4b: el hijo debe ejecutar ESTA clase, no la Sesion2 original
        orden.add(Sesion2_Modificada.class.getName());
        orden.add("hijo");
        Collections.addAll(orden, argumentos);

        return new ProcessBuilder(orden);
    }
}