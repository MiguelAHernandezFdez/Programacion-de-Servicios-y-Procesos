
public class Sesion1_MultiHilo_Grabada {
    public static void main(String[] args) throws InterruptedException {
//---------------------------------------------------------------
        /* Ejemplo del Contenido 1 de SesionMultihilo.md

        System.out.println("Inicio del programa");

        // Se crea un hilo
        Thread hilo = new Thread(() -> {
            System.out.println("Hola desde otro hilo");
        });

        // Con esto lo inicializas
        hilo.start();

        System.out.println("Fin del main");
         */

//---------------------------------------------------------------
        /* Ejemplo del Contenido 2 de SeisonMultihilo.md
        Thread hilo1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println("HILO A: " + i);
            }
        });

        Thread hilo2 = new Thread(() -> {
            for (int j = 1; j <= 5; j++) {
                System.out.println("HILO B: " + j);
            }
        });

        hilo1.start();
        hilo2.start();
         */

//---------------------------------------------------------------
        /* Ejemplo del Contenido 3 de SesionMultihilo.md
        Thread hilo1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println(
                        Thread.currentThread().getName()
                        + ":" + i
                );
            }
        });

        hilo1.run();
        hilo1.start();

        System.out.println("Programa terminado");
         */

//---------------------------------------------------------------
        /* Ejemplo del Contenido 4 de SesionMultihilo.md
        Thread corredor1 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println("Corredor 1: " + i);

                try  {
                    // Con esto hace que se duerma 5000 ms (5s)
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        Thread corredor2 = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                System.out.println("Corredor 2: " + i);

                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        corredor1.start();
        corredor2.start();

        // El join hace que hasta que no terminen los dos hilos no aparece "Carrera finalizada"
        corredor1.join();
        corredor2.join();

        System.out.println("Carrera finalizada");
         */

//---------------------------------------------------------------
        // Ejemplo del Contenido 5 de SesionMultihilo.md
        // Sumar un array utilizando dos hilos distintos
        // Inicializar el array que es el que va a atacar los dos hilos distintos
        int[] numeros = {4, 7, 2, 9, 5, 1, 8, 3};

        // El resultado que devuelve cada uno de los hilos
        int[] resultados = new int[2];

        // La longitud mitad del array de los numeros
        int mitad = numeros.length / 2;

        // Inicializo el hilo que va a estar sumando hasta la mitad del array
        Thread hilo1 = new Thread(() -> {
           // Inicializo una varia auxiliar que me va a representar la suma de este hilo
           int suma = 0;

           // Recorro desde la posicion 0 del array hasta la mitad del mismo
           for (int i = 0; i < mitad; i++) {
               // Sumo cada posicion a la variable auxiliar que tengo
               suma += numeros[i];
           }

            // A la variable que tengo inicializada para guardar el resultado le asigno mi variable auxiliar
            resultados[0] = suma;
        });

        // Inicializo el hilo que va a estar sumando desde la mitad de array hacia delante
        Thread hilo2 = new Thread(() -> {
           // Inicializo una variable auxiliar que va a representar la suma de este hilo
           int suma = 0;

           // Recorro todas las posiciones desde la mitad hacia delante
           for (int i = mitad; i < numeros.length; i++) {
               // Sumo cad posicion a la variable auxiliar que tengo
               suma += numeros[i];
           }

            // A la variable que tengo inicializada le asigna el valor de mi variable suma
            resultados[1] = suma;
        });

        // Inicializo los dos hilos
        hilo1.start();
        hilo2.start();

        // Espero que estos dos hilos terminen
        hilo1.join();
        hilo2.join();

        // Si tomo el total
        int total = resultados[0] + resultados[1];

        System.out.println("Primera mitad: " + resultados[0]);
        System.out.println("Segunda mitad: " + resultados[1]);
        System.out.println("Total: " + total);
    }
}
