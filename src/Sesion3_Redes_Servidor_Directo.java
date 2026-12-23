import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Semaphore;

public class Sesion3_Redes_Servidor_Directo {

    private static final int PUERTO = 5000;
    private static final int MAX_CLIENTES = 50;

    private static int entradas = 100;

    private static final Semaphore conexiones = new Semaphore(MAX_CLIENTES);

    public static void main(String[] args) {
        try(ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de venta de entradas iniciado");
            while (true){
                Socket cliente = servidor.accept();

                if (conexiones.tryAcquire()){
                    System.out.println("Nuevo cliente conectado");
                    HiloCliente hilo = new HiloCliente(cliente);
                    hilo.start();
                }else {
                    PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true);
                    salida.println("Servidor lleno.");
                    cliente.close();
                }
            }
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static synchronized String comprarEntradas(int cantidad){
        if (cantidad <= 0){
            return "Cantidad no valida";
        }

        if (cantidad <= entradas){
            entradas -= cantidad;
            return "Compra realizada. Entradas restantes: " + entradas;
        }else {
            return "No hay suficientes entradas disponibles.";
        }
    }

    public static synchronized int consultarEntradas(){
        return entradas;
    }

    static class HiloCliente extends Thread{
        private Socket cliente;

        public HiloCliente(Socket cliente){
            this.cliente = cliente;
        }

        @Override
        public void run(){
            try(
                    Socket socket = cliente;
                    BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter salida = new PrintWriter(socket.getOutputStream(), true)) {

                salida.println("Bienvenido a la venta de entradas.");

                String mensaje;

                while ((mensaje = entrada.readLine()) != null){
                    if (mensaje.equalsIgnoreCase("CONSULTAR")){
                        salida.println("Entradas disponibles: " + consultarEntradas());
                    } else if (mensaje.startsWith("COMPRAR ")) {
                        try {
                            int cantidad = Integer.parseInt(mensaje.substring(8).trim());
                            salida.println(comprarEntradas(cantidad));
                        }catch (NumberFormatException e){
                            salida.println("Cantidad no valida");
                        }
                    } else if (mensaje.equalsIgnoreCase("SALIR")) {
                        salida.println("Gracias por su visita");
                        break;
                    }else {
                        salida.println("Comando no reconocido");
                    }
                }

            }catch (IOException e){
                System.out.println("Error de conexion");
            }finally {
                conexiones.release();
            }
        }
    }
}
