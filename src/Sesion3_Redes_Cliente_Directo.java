import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Sesion3_Redes_Cliente_Directo {
    public static void main(String[] args) {
        try(
                Socket socket = new Socket("localhost", 5000);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                Scanner teclado = new Scanner(System.in)) {

            String bienvenida = entrada.readLine();
            System.out.println(bienvenida);

            if (bienvenida == null || bienvenida.startsWith("Servidor lleno")){
                return;
            }

            int opcion;

            do {
                System.out.println("1. Consultar entradas");
                System.out.println("2. Comprar entradas");
                System.out.println("3. Salir");
                System.out.println("Selecciona una opcion");
                opcion = teclado.nextInt();
                switch (opcion){
                    case 1:
                        salida.println("CONSULTAR");
                        System.out.println(entrada.readLine());
                        break;
                    case 2:
                        System.out.println("Cantidad de entradas: ");
                        int cantidad = teclado.nextInt();

                        salida.println("COMPRAR " + cantidad);
                        System.out.println(entrada.readLine());
                        break;

                    case 3:
                        salida.println("SALIR");
                        System.out.println(entrada.readLine());
                        break;

                    default:
                        System.out.println("Opcion incorrecta");
                }
            }while (opcion != 3);
        }catch (IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

}
