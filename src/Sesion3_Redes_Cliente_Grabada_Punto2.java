// añadir un cliente mínimo

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

public class Sesion3_Redes_Cliente_Grabada_Punto2 {
    public static void main(String[] args) throws IOException {
        try (Socket conexion = new Socket()) {
            conexion.connect(new InetSocketAddress("127.0.0.1", 5003), 3000);
            System.out.println("Conectado al servidor.");
        }
    }
}

// Este ejemplo solo demuestra el establecimiento de conexiones. No intercambia mensajes.
