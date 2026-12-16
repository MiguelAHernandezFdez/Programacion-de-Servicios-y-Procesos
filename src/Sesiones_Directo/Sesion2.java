package Sesiones_Directo;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sesion2 {
    public static void main(String[] args) throws IOException, InterruptedException {
        // Si se ejecuta como hijo, realiza sus tareas y termina
        if (args.length > 0 && args[0].equals("hijo")) {
            String etiqueta = args.length>1 ? args[1] : "Hijo";
            ejecutarHijo(etiqueta);
            return;
        }

        // Estoy pasando esto como hijos
        Process[] hijos = new Process[2];

        System.out.println("PADRE PID = " + ProcessHandle.current().pid());

        for(int i = 0; i< hijos.length; i++){
            hijos[i] = prepararHijo("H" + (i+1)).inheritIO().start();
            System.out.println("CREADO H" + (i+1));
        }

        for(int i = 0; i< hijos.length; i++){
            int codigo = hijos[i].waitFor();
            System.out.println("ESTADO H" + (i+1) + " TERMINADO, codigo = " + codigo);
        }
    }
    // Define el proceso de cada proceso hijo
    static void ejecutarHijo(String etiqueta) throws InterruptedException {
        int[] resultados = new int[2];

        // Creo el hilo A pero con esto no lo inicializo
        Thread a = new Thread(() -> tarea(resultados, 0, 10,etiqueta), etiqueta + "-A");
        Thread b = new Thread(() -> tarea(resultados, 1, 20,etiqueta), etiqueta + "-B");

        // Inicio los hilos
        a.start();
        b.start();

        // El hilo principal espera a que termine los dos hilos
        a.join();
        b.join();

        System.out.println(etiqueta + " PID = " + ProcessHandle.current().pid());
    }

    // Creo una tarea que es lo que va a hacer cada hilo
    static void tarea(int[] resultados, int posicion, int valor, String etiqueta){
        // Muestra la etiqueta y el nombre del hilo
        System.out.println(etiqueta + " hilo = " + Thread.currentThread().getName() + " PID = " + ProcessHandle.current().pid());

        try {
            Thread.sleep(10_000);

            // Modificar la posicion de resultados con el valor
            resultados[posicion] = valor;
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            System.err.println(etiqueta + " interrumpido.");
        }
    }

    // Todo esto para hacer el comando "java -cp Sesion2 hijo argumentos1 argumentos2"
    // Metodo que prepara el proceso
    static ProcessBuilder prepararHijo(String... argumentos){
        // Construir el ejecutable
        String ejecutable = Path.of(
                System.getProperty("java.home"), "bin",
                System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java"
        ).toString();

        // Creo que una lista que me va a servir para definir el comando
        List<String> orden = new ArrayList<>();

        orden.add(ejecutable);
        orden.add("-cp");
        // Añado el classpath del Padre
        orden.add(System.getProperty("java.class.path"));
        orden.add(Sesion2.class.getName());
        orden.add("hijo");
        Collections.addAll(orden, argumentos);

        // Retorna el proceso
        return new ProcessBuilder(orden);
    }

}
