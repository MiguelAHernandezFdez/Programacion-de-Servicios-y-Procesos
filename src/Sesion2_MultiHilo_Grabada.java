import java.util.concurrent.CountDownLatch;

public class Sesion2_MultiHilo_Grabada {
    public static void main(String[] args) throws InterruptedException {
        // ejemplo1();
        //ejemplo2();
        ejemplo3();
    }

    // Clase que se llame Contador
    static class Contador{
        // Este objeto actua como monitor
        private final Object monitor = new Object();

        // Esta variable esta compartida entre los hilos
        private int valor = 0;

        void incrementar() {
            // Solo un hilo va a poder entrar al mismo tiempo en los bloques protegidos por el monitor
            synchronized (monitor){
                valor++;
            }
            // Si no pusieramos el synchronized (solo valor++) el resultado seria, por ejemplo, 13487 en vez de 20000,
            // ya que ambos hilos estan intentando acceder a la misma variable con diferentes tiempos
            // (por lo que la variable no tiene que ser exactamente la misma)
        }

        int consultar() {
            // Tambien protegemos la lectura con el mismo monitor
            synchronized (monitor) {
                return valor;
            }
        }
    }

    // Ejemplo 1: proteger una variable compartida
    public static void ejemplo1() throws InterruptedException {
        // Los dos hilos van a compartir este contador
        Contador contador = new Contador();

        // Cada hilo incrementa el contador 10000 veces
        Runnable tarea = () -> {
            for (int i=0; i<10000; i++) {
                contador.incrementar();
            }
        };

        // Creamos los hilos
        Thread primero = new Thread(tarea, "primero");
        Thread segundo = new Thread(tarea, "segundo");

        // Arrancamos ambos
        primero.start();
        segundo.start();

        // Esperamos a que terminen
        primero.join();
        segundo.join();

        System.out.println("Resultado: " + contador.consultar());
    }

    // El monitor lo que hace es que los dos hilos realicen simultáneamente esa modificación sobre el mismo contador.
    // Ademas, sincronizar los accesos a la variable con el mismo monitor permite que los hilos observen los cambios correctamente.

    // En este caso introducimos una condicion compartida (aquello que represento a partir de un booleano)
    static class Puerta{

        // Monitor que protege la condicion
        private final Object monitor = new Object();

        // Todas las lecturas y escrituras se hacen por el monitor
        private boolean abierta = false;

        void esperarApertura() throws InterruptedException {

            // Adquiere el monitor
            synchronized (monitor) {
                // Mientras la condicion no permita continuar, debe de esperar
                while (!abierta) {
                    System.out.println("HILO: La puerta está cerrada.");

                    // Esperamos y liberamos el monitor
                    // Cuando el while termine normalmente, recuperamos lo que es el monitor
                    monitor.wait();
                }

                // Solo llegamos aqui si la puerta se encuentra abierta
                System.out.println("HILO: La puerta está abierta, continúa.");
            }
        }

        void abrir() {
            // Adquiero de nuevo el monitor
            synchronized (monitor) {

                // Primero modifico la condicion
                abierta = true;

                // Despues aviso a los demas hilos que estan en espera que pueden continuar
                monitor.notifyAll();
                // El monitor se libera al salir del bloque
            }
        }
    }

    // Ejemplo 2: Espera una señal con wait() y notifyAll().
    public static void ejemplo2() throws InterruptedException {
        Puerta puerta = new Puerta();

        // Crear un hilo que espera la apertura
        Thread trabajador = new Thread(() -> {
            try {
                puerta.esperarApertura();
                System.out.println("TRABAJADOR: realizo mi tarea");
            }catch (InterruptedException e){
                // Interrumpo el hilo
                Thread.currentThread().interrupt();
                System.out.println("TRABAJADOR: espera interrumpida");
            }
        });

        // Arranco el trabajador
        trabajador.start();

        try {
            // Esta pausa sirve para esperar visualmente las fases de la puerta
            Thread.sleep(1000);

            System.out.println("Main: abro la puerta");

            // Modificamos la condicion y avisa
            puerta.abrir();
        } finally {
            // Si main fue interrumpido antes de abrir
            if (Thread.currentThread().isInterrupted()) {
                trabajador.interrupt();
            }

            // El trabajador pueda terminar
            trabajador.join();
        }
    }

    static class Trabajador implements Runnable{
        // Monitor utilizado para proteger la condicion y para realizar un wait/notifyAll
        private final Object monitor = new Object();

        // El trabajador empieza pausado

        // Todas las lecturas y escrituras de esta variable se realizan dentro del synchronized
        private boolean pausado = true;

        // Señal de una unica utilizacion
        // Indica el trabajador llego a su primera espera
        private final CountDownLatch puerta = new CountDownLatch(1);

        void esperarPrimeraPausa() throws InterruptedException {
            // Main espera hasta que el trabajador reduzca el contador a 0
            puerta.await();
        }

        void reanudar() {

            // Adquiero la variable que es el monitor que protege el pausado
            synchronized (monitor) {

                // La condicion permite continuar
                pausado = false;

                // Avisamos a quien esperan este monitor
                monitor.notifyAll();
            }
        }

        void pausar() {

            // Adquiero la variable monitor
            synchronized (monitor) {
                pausado = true;
            }
        }

        @Override
        public void run() {

            // Variable local: solo lo utiliza este hilo
            int paso = 0;

            try {

                // Continuamos mientras no este interrumpido
                while (!Thread.currentThread().isInterrupted()){
                    // Adquiero el monitor
                    synchronized (monitor) {
                        // Usamos un while para comprobar la condicion despues del despertar
                        while (pausado) {
                            // Señalo la primera llegada
                            puerta.countDown();

                            // Liberamos el monitor
                            monitor.wait();
                        }
                    }
                    paso++;
                    System.out.println("Paso " + paso + " de " + Thread.currentThread().getName());

                    // Pausar para una mejor ejecucion
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                // Realizo la interrupcion del hilo
                Thread.currentThread().interrupt();
                System.out.println("TRABAJADOR: interrupción atendida.");
            }finally {
                System.out.println("TRABAJADOR finalizado");
            }
        }
    }

    // Ejemplo 3: Pausar, reanudar y cancelar un trabajador.
    public static void ejemplo3() throws InterruptedException {
        // Creo el hilo que ejecuta la clase anterior
        Trabajador tarea = new Trabajador();
        Thread hilo = new Thread(tarea, "Controlado");

        // Podemos decir que tiene una prioridad normal de ejecucion
        hilo.setPriority(Thread.NORM_PRIORITY);

        System.out.println("Antes: " + hilo.getState());

        // Arranco el trabajador
        hilo.start();

        try {
            // Esperamos a que llegue a la primera zona de pausa
            tarea.esperarPrimeraPausa();

            System.out.println("Observacion final: " + hilo.getState());

            System.out.println("MAIN: reanudar");

            tarea.reanudar();

            Thread.sleep(1000);

            System.out.println("MAIN: solicitar pausa");

            tarea.pausar();

            System.out.println("PAUSA SOLICITADA");

            Thread.sleep(700);

            System.out.println("Observacion en pausa: " + hilo.getState());

            System.out.println("MAIN: reanudar");

            tarea.reanudar();

            Thread.sleep(600);

        }finally {
            System.out.println("MAIN: solicita informacion");
            hilo.interrupt();
            hilo.join();

            System.out.println("Despues: " + hilo.getState());
        }
    }

}
