// Vemos tres peticiones que van a utilizar la misma conexión.
// El servidor tendrá un bucle: leer, responder y volver a leer.
// Solo saldrá cuando reciba salir o cuando el cliente cierre su salida.

import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Sesion2_Redes_Grabada_Punto2 {

    private static final int PUERTO = 5002;

    public static void main(String[] args) throws IOException {
        if  (args.length != 1) {
            throw new IllegalArgumentException("Usa: servidor o cliente");
        }

        switch (args[0]) {
            case "servidor":
                servidor();
                break;

            case "cliente":
                cliente();
                break;

            default:
                throw new IllegalArgumentException("Usa: servidor o cliente");
        }
    }

    // Envía una linea completa
    static void enviar (BufferedWriter salida, String mensaje) throws IOException {
        // Escribimos el contenido y su separador
        salida.write(mensaje);
        salida.write("\n");

        // Envía todos los caracteres que se encuentre en el interior del canal de comunicación.
        salida.flush();
    }

    static void cliente() throws IOException {
        try(
                Socket conexion = new Socket();
                ) {
            // Intento establecer la conexión durante un máximo de tres segundos.
            conexion.connect(new InetSocketAddress("127.0.0.1", PUERTO), 3000);

            // Con esto recibo todo lo que se envía a traves del servidor que se ha conectado
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));

            // Con esto escribo todo lo que necesita para poder enviar información al servidor
            BufferedWriter salida = new BufferedWriter(
                    new OutputStreamWriter(conexion.getOutputStream(), StandardCharsets.UTF_8));

            // Mando ahora todas las peticiones que van a viajar por el mismo socket
            String[] mensajes = {"Hola", "Estoy aprendiendo TCP", "SALIR"};

            for (String mensaje : mensajes) {
                // Envío el mensaje al servidor
                enviar(salida, mensaje);

                // Depues de enviar espero una respuesta
                String respuesta = entrada.readLine();

                if  (respuesta == null) {
                    throw new IOException("El servidor cerró sin responder");
                }

                System.out.println(mensaje + " -> " + respuesta);

                // Si mando salir cierro el proceso
                if (mensaje.equals("SALIR")) {
                    break;
                }
            }

        }
    }

    static void servidor() throws IOException {
        // Cerramos automáticamente el puerto de escucha al terminar
        try (
                ServerSocket escucha = new ServerSocket();
                ){

            // Solo aceptamos conexiones desde el mismo equipo
            escucha.bind(new InetSocketAddress("127.0.0.1", PUERTO));

            System.out.println("Servidor esperando en " + PUERTO);

            // accept espera hasta que llegue un cliente, y este simplemente utiliza una conexión.
            try (Socket conexion = escucha.accept()) {
                System.out.println("Cliente conectado");

                BufferedReader entrada = new BufferedReader(
                        new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));


                BufferedWriter salida = new BufferedWriter(
                        new OutputStreamWriter(conexion.getOutputStream(), StandardCharsets.UTF_8));

                String peticion;

                while ((peticion = entrada.readLine()) != null) {
                    System.out.println("Recibido: " + peticion);

                    if  (peticion.equals("SALIR")) {
                        enviar(salida, "BYE");
                        break;
                    }

                    // Respondemos sin cerrar el socket
                    enviar(salida, "RECIBIDO: " + peticion);
                }
            }
        }
    }
}
// El socket del cliente se crea antes del for. Por tanto, en este ejemplo se ve claro que reutiliza la misma conexión.
// En el servidor, accept() también se ejecuta una solo vez. Lo que repite es la lectura de peticiones.

// Este servidor atiende un único cliente y después termina. Para volver a probarlo tienes que arrancarlo de nuevo.
