import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Sesion1_Redes_Servidor_Grabada {
    // Dos constantes que van a ser quien figure como connexion de nuestro servidor
    static final String HOST = "127.0.0.1"; // Este host es el que representa a mi máquina local
    static final int PUERTO = 5001; // Este puerto por el que entra la información a mi servidor

    static void servidor() throws IOException {
        // ServerSocket me permite crear un servidor que se comunica mediante un HOST y un PUERTO
        try (ServerSocket escucha = new ServerSocket()) {
            // Inicializo aquí cuál es mi puerto y cuál es mi host
            escucha.bind(new InetSocketAddress(HOST, PUERTO));
            // Si intenta inicializar y en 60 segundos no ha inicializado que de problemas de tiempo
            escucha.setSoTimeout(60_000);
            System.out.println("ESCUCHANDO");

            // Si el servidor concibe que está teniendo algún tiempo de conexión me lo notifica
            try (Socket conexion = escucha.accept()) {
                System.out.println("CONECTADO: " + conexion.getRemoteSocketAddress());

                // Vamos a incorporar la petición mandada al servidor mediante un lector
                BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream(),
                        StandardCharsets.UTF_8));

                // Tomamos lo que se ha enviado mediante un string
                String peticion = entrada.readLine();

                if (peticion == null) {
                    // Se cierra el servidor sin ningún tipo de información llegada
                    System.out.println("El cliente cerro sin enviar ninguna petición.");
                    return;
                }

                String respuesta = "ERROR FORMATO";

                // Hace la comprobacion para enviar al cliente una respuesta por parte del servidor
                if (peticion.startsWith("Hola") && peticion.length() >5) {
                    respuesta = "OK " + peticion.substring(5);
                }

                BufferedWriter salida = new BufferedWriter(new OutputStreamWriter(conexion.getOutputStream(),
                        StandardCharsets.UTF_8));

                salida.write(respuesta);
                salida.write("\n");
                salida.flush();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        servidor();

    }
}
