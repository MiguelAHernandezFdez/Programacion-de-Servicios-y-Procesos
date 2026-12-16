package Sesiones_Grabadas;

import java.util.ArrayList;
import java.util.Collections;

/*
 * =====================================================================
 *  Sesion2_Modificada - Un proceso hijo con dos hilos
 * =====================================================================
 *
 *  QUÉ HACE ESTE PROGRAMA
 *  ----------------------
 *  Un proceso PADRE crea un proceso HIJO (con la etiqueta "Taller").
 *  El hijo crea dos HILOS (A y B) que trabajan al mismo tiempo. Al
 *  final, el hijo muestra un resultado y el padre espera a que termine.
 *
 *      PADRE
 *       |-- HIJO "Taller" (proceso) --> hilos A y B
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
 *         java -cp <classpath> Sesiones_Grabadas.Sesion2_Modificada hijo Taller
 *     Es decir: se vuelve a lanzar ESTE MISMO programa, pero ahora con
 *     los argumentos "hijo" y "Taller".
 *     - java.home       -> usa la misma instalación de Java que el padre.
 *     - os.name         -> elige "java.exe" en Windows o "java" en Linux.
 *     - java.class.path -> le dice al hijo dónde están las clases.
 *
 *  3. ProcessBuilder.start() lanza el hijo. inheritIO() hace que lo que
 *     imprima el hijo salga en nuestra misma consola.
 *
 *  4. El padre comprueba con isAlive() que el hijo está vivo (true).
 *
 *  5. El hijo arranca por main(), igual que el padre. Por eso main()
 *     empieza con un "if" que mira los argumentos:
 *     - Si args[0] es "hijo" -> soy el HIJO: llamo a ejecutarHijo() con
 *       mi etiqueta y termino con "return".
 *     - Si no hay argumentos  -> soy el PADRE: sigo con su código.
 *     IMPORTANTE: sin ese "if", el hijo se creería padre y lanzaría otro
 *     hijo, que lanzaría otro, y así sin fin.
 *
 *  6. En ejecutarHijo() el hijo crea los hilos A y B:
 *     - new Thread(...) solo CREA el hilo; su estado es NEW.
 *     - start() lo ARRANCA. A y B trabajan a la vez.
 *     - join() hace que el hijo ESPERE a que cada hilo termine.
 *       Después, el estado del hilo es TERMINATED.
 *
 *  7. Cada hilo ejecuta tarea(): imprime su nombre y su PID, duerme
 *     10 segundos (Thread.sleep) y escribe un número en el array
 *     "resultados". A escribe en la posición 0 y B en la posición 1,
 *     así no se pisan. El sleep no hace trabajo real: solo da tiempo
 *     para observar los procesos mientras están vivos.
 *
 *  8. Tras los join(), el hijo suma las dos posiciones del array
 *     (10 + 20 = 30) y lo muestra. Como A y B trabajan a la vez, la
 *     espera total es de unos 10 segundos, no 20.
 *
 *  9. Mientras tanto, el padre está parado en waitFor(), esperando al
 *     hijo. Cuando el hijo acaba, waitFor() devuelve su código de salida
 *     (0 = terminó bien) y isAlive() ya da false.
 *
 *
 *  QUÉ OBSERVAR AL EJECUTARLO
 *  --------------------------
 *  - El PID del padre y el del hijo son DISTINTOS: son procesos
 *    diferentes.
 *  - El PID que muestra "Taller" coincide con el de "HIJO CREADO".
 *  - Los hilos A y B tienen el MISMO PID que el hijo: son hilos del
 *    mismo proceso.
 *  - El estado del hilo A pasa de NEW (antes de start) a TERMINATED
 *    (después de join).
 *  - El orden de algunas líneas puede cambiar en cada ejecución, porque
 *    es el sistema operativo quien decide qué hilo va primero.
 *  - Durante esos 10 segundos, en una terminal:  pgrep -af Sesion2
 *    debe mostrar 2 procesos: el padre y el hijo.
 * =====================================================================
 */
public class Sesion2_Modificada {
    public static void main(String[] args) throws Exception {
        // CAMBIO 1: ¿soy padre o hijo?
        // El padre lanza al hijo con: ... Sesion2_Modificada hijo Taller
        // Así que en el hijo: args[0] = "hijo" y args[1] = "Taller"
        if (args.length >= 2 && "hijo".equals(args[0])) {
            ejecutarHijo(args[1]);
            return; // El hijo termina aquí y NO sigue con el código del padre
        }

        // A partir de aquí solo llega el PADRE
        System.out.println("PADRE PID = " + ProcessHandle.current().pid());
        // inheritIO permite observar la salida del hijo directamente en mi consola
        Process hijo = prepararHijo("Taller").inheritIO().start();

        System.out.println("HIJO CREADO: " + hijo.pid());
        System.out.println("Vivo al consultar = " + hijo.isAlive());
        // Con esto espera el hilo main del padre
        int codigo = hijo.waitFor();
        System.out.println("HIJO TERMINADO codigo = " + codigo);
        // CAMBIO 2: faltaba mostrar el valor
        System.out.println("Vivo despues = " + hijo.isAlive());
    }

    static void ejecutarHijo(String etiqueta) throws InterruptedException {
        System.out.println(etiqueta + " PID= " + ProcessHandle.current().pid());
        // Los dos hilos comparten este array y se ejecutan al mismo tiempo
        int[] resultados = new int[2];
        Thread a = new Thread(() -> tarea(resultados, 0, 10), "A");
        Thread b = new Thread(() -> tarea(resultados, 1, 20), "B");

        // CAMBIO 3: estado antes de arrancar, para compararlo con el de después
        System.out.println("A antes de start = " + a.getState());

        // Inicializo los dos hilos
        a.start();
        b.start();

        // Join
        a.join(); // Espera que termine el hilo A
        b.join(); // Espera que termine el hilo B
        System.out.println("A despues de join = " + a.getState());
        System.out.println("Suma compartida = " + (resultados[0] + resultados[1]));
    }

    static ProcessBuilder prepararHijo(String... argumentos) {
        // Construye: java -cp <classpath> Sesiones_Grabadas.Sesion2_Modificada hijo Taller
        String ejecutable = java.nio.file.Path.of(
                System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java"
        ).toString();

        java.util.List<String> orden = new ArrayList<>();
        orden.add(ejecutable);
        orden.add("-cp");
        orden.add(System.getProperty("java.class.path"));
        // CAMBIO 4: el hijo debe ejecutar ESTA clase, no la Sesion2 original
        orden.add(Sesion2_Modificada.class.getName());
        orden.add("hijo");
        Collections.addAll(orden, argumentos);

        return new ProcessBuilder(orden);
    }

    // La tarea que hace cada hilo dentro del proceso hijo
    static void tarea(int[] resultados, int posicion, int valor) {
        System.out.println("INICIO hilo = " + Thread.currentThread().getName() + " PID= "
                + ProcessHandle.current().pid());
        try {
            // Ventana de observación: espera artificial, no trabajo de la CPU
            Thread.sleep(10_000);
            resultados[posicion] = valor;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Tarea interrumpida");
        }
    }
}