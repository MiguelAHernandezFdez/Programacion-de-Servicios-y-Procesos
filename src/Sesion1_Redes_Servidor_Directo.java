import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Sesion1_Redes_Servidor_Directo {

    private static final int PUERTO = 5000;

    public static void main(String[] args) throws IOException {

        try (
                ServerSocket servidor= new ServerSocket(PUERTO);
                ){
            System.out.println("Servidor escuchando en el puerto " + PUERTO);

            // Manejo las conexiones con un hilo para cada conexión
            while (true){
                Socket cliente = servidor.accept();

                new Thread(() -> atenderCliente(cliente)).start();
            }
        }
    }

    private static void atenderCliente (Socket cliente) {

        try (
                Socket conexion = cliente;
                BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter salida = new PrintWriter(conexion.getOutputStream(), true, StandardCharsets.UTF_8)
                ){

            BigInteger primero = pedirNumero(entrada, salida, "Dame el primer número.");
            if (primero == null) {
                return;
            }

            BigInteger segundo = pedirNumero(entrada, salida, "Dame el segundo número.");
            if (segundo == null) {
                return;
            }

            salida.println("SUMA " + primero.add(segundo));
        }catch (IOException e){
            System.err.println("Error de conexión con el cliente: " + e.getMessage());
        }
    }

    // BigInteger esto es lo que nos permite es enviar un número con mayor número de recorrido
    private static BigInteger pedirNumero (BufferedReader entrada, PrintWriter salida, String pregunta) throws IOException {
        String mensaje = pregunta;

        while (true) {
            salida.println(mensaje);

            // Al final aquí tomo como voy a enviar la comunicación al cliente
            String respuesta = entrada.readLine();

            if  (respuesta == null) {
                // El cliente cierra la conexión
                return null;
            }

            try {
                return new BigInteger(respuesta.trim());
            } catch (NumberFormatException e) {
                mensaje = "Introduce un numero válido.";
            }
        }
    }
}
