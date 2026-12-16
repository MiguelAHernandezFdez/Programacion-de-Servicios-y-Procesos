// El producto envia los numero del 1 al 5
// Cuando termine, va a poner un -1 en la cola
// Ese numero esta reservado: significa no quedan mas datos. Y a esta en programacion se le dennomina centinela

// Que la cola quede vacia en su momento no demuestra el producto haya terminado
// Puede estar esperando al siguiente dato
// Por eso el consumidor espera un take()

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Sesion4_MultiHilo_Grabada_Ejemplo02 {
    // Los datos validos van del 1 al 5. El -1 se reserva para el cierre.
    private static final int FIN = -1;

    public static void main(String[] args) throws InterruptedException {
        // el productor y el consumidor van a compartir esta misma cola
        BlockingQueue<Integer> cola = new ArrayBlockingQueue<>(2);

        // Creamos el hilo que va a ser el productor que va a introducir datos en mi cola
        Thread productor = new Thread(() -> {
           try {
               // Si la cola se llena, put espera a que quede un hueco
               for (int numero = 0; numero <= 5; numero++){
                   cola.put(numero);
               }

               // El centinela entra despues de todos los datos
               cola.put(FIN);
           }catch (InterruptedException e){
               // Restauramos la marca y abandonamos la tarea
           }
        }, "Productor");

        Thread consumidor = new Thread(() -> {
           try {
               while (true){
                   // Si la cola esta vacia, take espera sin hacer un bucle de consulta
                   int dato = cola.take();

                   // El centinela es una orden, no lo procesamos como dato
                   if (dato == FIN){
                       System.out.println("Consumidor: fin recibido");
                       break;
                   }

                   System.out.println("Consumidor: proceso " +dato);
               }
           }catch (InterruptedException e){
               // take puede tambien interrumpirse minetras espera
               Thread.currentThread().interrupt();
           }
        }, "Consumidor");

        // Arrancamos ambos antes de la terminacion de ninguno
        consumidor.start();
        productor.start();

        try {
            productor.join();
            consumidor.join();
        }finally {
            // Si el main deja de esperar por una interrupcion, pide tambien que los trabajadores salgan del put o take
            productor.interrupt();
            consumidor.interrupt();
        }
        System.out.println("Main: ambos hilos han terminado,");
    }
}

// put y take ya resuelven la espera por huecos y por datos
// Gracias a estos metodos no tenemos que escribir nuestro propio wait y notifyAll para gestionar la cola
// Fijaros tambien que esperamos con un join despues de arrancar los datos

// Si arrancamos al productor y espera a que termine antes de arrnacar el consumido, el productor llenaria las dos plaza
// que tiene la cola y se quedaria esperando a que retirase un dato
