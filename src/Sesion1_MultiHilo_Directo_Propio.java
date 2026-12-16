import java.util.concurrent.ThreadLocalRandom;

public class Sesion1_MultiHilo_Directo_Propio {
    public static void main(String[] args) throws InterruptedException {

        Thread coche_1 = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + " -> Coche 1: " + i + " km");

                try {
                    // Genera un número aleatorio entre 100 (inclusivo) y 501 (exclusivo)
                    long tiempoDormido =  ThreadLocalRandom.current().nextLong(100, 501);
                    Thread.sleep(tiempoDormido);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        Thread coche_2 = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + " -> Coche 2: " + i + " km");

                try {
                    // Genera un número aleatorio entre 100 (inclusivo) y 501 (exclusivo)
                    long tiempoDormido =  ThreadLocalRandom.current().nextLong(100, 501);
                    Thread.sleep(tiempoDormido);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        Thread coche_3 = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + " -> Coche 3: " + i + " km");

                try {
                    // Genera un número aleatorio entre 100 (inclusivo) y 501 (exclusivo)
                    long tiempoDormido =  ThreadLocalRandom.current().nextLong(100, 501);
                    Thread.sleep(tiempoDormido);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });

        coche_1.start();
        coche_2.start();
        coche_3.start();

        coche_1.join();
        coche_2.join();
        coche_3.join();

        System.out.println("Todos los coches han terminado la carrera");
    }
}
