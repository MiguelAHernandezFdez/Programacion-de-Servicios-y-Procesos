// El servidor ya no va a repetir cualquier frase. Va a interpretar una orden.
// Cada petición tendrá tres partes. El nombre de la operación y dos números. Por ejemplo: SUMA 4 7
// Si la petición es correcta responderá OK 11. Si no lo es, responderá un erro sin terminar inmediatamente la sesión.
// El servidor va a atender como máximo 5 peticiones en esa conexión

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Sesion2_Redes_Grabada_Punto3 {
    private static final int PUERTO = 5002;
    private static final int MAX_PETICIONES = 5;

    public static void main(String[] args) throws IOException {
        if  (args.length == 0) {
            throw new IllegalArgumentException("Usa servidor o cliente");
        }

        switch (args[0]) {
            case "servidor":
                servidor();
                break;
            case "cliente":
                String[] peticiones = new String[]{"SUMA 4 7", "RESTA 10 20", "SUMA 10 20", "SALIR"};
                cliente(peticiones);
                break;
            default:
                throw new IllegalArgumentException("Usa servidor o cliente");
        }
    }

    static BufferedReader lector (Socket conexion) throws IOException {
        return new BufferedReader(
                new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));
    }

    static BufferedWriter escritor (Socket conexion) throws IOException {
        return new BufferedWriter(
                new OutputStreamWriter(conexion.getOutputStream(), StandardCharsets.UTF_8));
    }

    static void enviar(BufferedWriter salida, String mensaje) throws IOException {

        // No permitimos introducir otro mensaje dentro de la línea
        if (mensaje.contains("\n") || mensaje.contains("\r")) {
            throw new IOException("El mensaje no puede contener saltos de línea");
        }

        salida.write(mensaje);
        salida.write("\n");
        salida.flush();
    }

    static String responder(String peticion) {

        // Quitar espacios de los extremos
        String texto = peticion.trim();

        if (texto.equals("SALIR")) {
            return "BYE";
        }

        String[] partes = texto.split("\\s+");

        if (partes.length != 3) {
            return "ERROR FORMATO";
        }

        if (!partes[0].equals("SUMA")) {
            return "ERROR OPERACIÓN";
        }

        try {
            // Convierto los operandos de texto a números
            long primero = Long.parseLong(partes[1]);
            long segundo = Long.parseLong(partes[2]);

            long resultado = Math.addExact(primero, segundo);

            return "OK " + resultado;
        } catch (NumberFormatException e) {
            return "ERROR NÚMERO";
        } catch(ArithmeticException e) {
            return "ERROR DESBORDAMIENTO";
        }
    }

    static void servidor() throws IOException {
        try (
                ServerSocket escucha = new ServerSocket();
                ){

            // Solo aceptamos conexiones desde el mismo equipo
            escucha.bind(new InetSocketAddress("127.0.0.1", PUERTO));

            System.out.println("Servidor esperando en " + PUERTO);

            // accept espera hasta que llegue un cliente, y este simplemente utiliza una conexión.
            try (Socket conexion = escucha.accept()) {
                BufferedReader entrada = lector(conexion);
                BufferedWriter salida = escritor(conexion);

                for  (int i = 0; i < MAX_PETICIONES; i++) {
                    String peticion = entrada.readLine();

                    if(peticion == null) {
                        System.out.println("El cliente a cerrado");
                        return;
                    }

                    String respuesta = responder(peticion);

                    // También respondemos las peticiones incorrectas
                    enviar(salida, respuesta);

                    System.out.println(peticion + " -> " + respuesta);

                    if (respuesta.equals("BYE")) {
                        return;
                    }
                }

                System.out.println("Limite de 5 peticiones alcanzado");
            }
        }
    }

    static void cliente(String[] peticiones) throws IOException {
        if (peticiones.length > MAX_PETICIONES) {
            throw new IllegalArgumentException("Máximo de 5 peticiones");
        }

        try(
                Socket conexion = new Socket();
        ) {
            // Intento establecer la conexión durante un máximo de tres segundos.
            conexion.connect(new InetSocketAddress("127.0.0.1", PUERTO), 3000);

            // Con esto recibo todo lo que se envía a traves del servidor que se ha conectado
            BufferedReader entrada = lector(conexion);

            // Con esto escribo todo lo que necesita para poder enviar información al servidor
            BufferedWriter salida = escritor(conexion);

            for (String peticion : peticiones) {
                // Envío el mensaje al servidor
                enviar(salida, peticion);

                // Depues de enviar espero una respuesta
                String respuesta = entrada.readLine();

                if  (respuesta == null) {
                    throw new IOException("El servidor cerró sin responder");
                }

                System.out.println(peticion + " -> " + respuesta);

                // Si mando salir cierro el proceso
                if (respuesta.equals("SALIR")) {
                    break;
                }
            }
        }
    }
}
