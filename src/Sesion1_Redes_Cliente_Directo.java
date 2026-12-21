import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Sesion1_Redes_Cliente_Directo {
    public static void main(String[] args) throws IOException {
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));

        try (
                Socket conexion = new Socket("localhost", 5000);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter salida = new PrintWriter(conexion.getOutputStream(), true, StandardCharsets.UTF_8);
                ){

            String mensaje;

            while((mensaje = entrada.readLine()) != null){
                if(mensaje.startsWith("SUMA ")){
                    System.out.println("La suma es de " + mensaje.substring(5));
                    return;
                }

                System.out.println(mensaje);

                String respuesta = teclado.readLine();
                if(respuesta == null){
                    return;
                }

                salida.println(respuesta);
            }
        }
    }
}
