import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Ahora cada conexión admite hasta 5 peticiones.
// SUMA 4 7 -> OK 11
// SUMA hola 2 -> ERROR NUMERO
// ESPERA -> Tras dos segundos: OK LISTO
// SALIR -> BYE

// La orden ESPERA no tiene ninguna utilidad de negocio. La añadimos para ver con claridad que un trabajador puede
// estar ocupado mientras otro atiende una suma.
public class Sesion3_Redes_Grabada_Punto3 {

    private static final int PUERTO = 5003;
    private static final int MAX_CLIENTES = 3;
    private static final int MAX_PETICIONES = 5;

    private static final int MAX_LONGITUD = 256;

    static BufferedReader lector(Socket conexion) throws IOException {
        return new BufferedReader(
                new InputStreamReader(
                        conexion.getInputStream(), StandardCharsets.UTF_8));
    }

    static BufferedWriter escritor(Socket conexion) throws IOException{
        return new BufferedWriter(
                new OutputStreamWriter(
                        conexion.getOutputStream(), StandardCharsets.UTF_8));
    }

    static void enviar(BufferedWriter salida, String texto) throws IOException{
        // El protocolo utiliza una unica línea por mensaje
        if (texto.length() > MAX_LONGITUD || texto.contains("\n") || texto.contains("\r")){
            throw new IOException("Mensaje no es permitido");
        }

        salida.write(texto);
        salida.write("\n");
        salida.flush();
    }

    static String recibir(BufferedReader entrada) throws IOException{
        StringBuilder texto = new StringBuilder();
        int caracter;

        while ((caracter = entrada.read()) != -1){
            if (caracter == '\n'){
                return texto.toString();
            }

            texto.append((char) caracter);
        }

        if (texto.length() != 0){
            throw new EOFException("Mensaje incompleto: falta LF");
        }

        return null;
    }

    static String responder(String peticion) throws InterruptedException{
        if (peticion.equals("SALIR")){
            return "BYE";
        }
        if (peticion.equals("ESPERA")){
            // Se duerme el trabajador de este cliente
            Thread.sleep(2000);
            return "OK LISTO";
        }

        String[] partes = peticion.trim().split("\\s+");

        if (partes.length != 3){
            return "ERROR FORMATO";
        }

        if (!partes[0].equals("SUMA")){
            return "ERROR OPERACION";
        }

        try {
            long primero = Long.parseLong(partes[1]);
            long segundo = Long.parseLong(partes[2]);

            // Detectar si el resultado no cabe en un long
            return "OK " + Math.addExact(primero, segundo);
        }catch (NumberFormatException e){
            return "ERROR NUMERO";
        }catch (ArithmeticException e){
            return "ERROR DESBORDAMIENTO";
        }
    }

    static void atender(Socket conexion){
        // El trabajador cierra el socket al terminar su sesión
        try(conexion) {
            conexion.setSoTimeout(5000);
            BufferedReader entrada = lector(conexion);
            BufferedWriter salida = escritor(conexion);

            for (int i = 0; i < MAX_PETICIONES; i++){
                String peticion = recibir(entrada);

                if (peticion == null){
                    return;
                }

                System.out.println(Thread.currentThread().getName() + " recibe: " + peticion);

                String respuesta = responder(peticion);

                System.out.println(Thread.currentThread().getName() + " responde: " + respuesta);

                enviar(salida, respuesta);

                if (peticion.equals("SALIR")){
                    return;
                }
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }catch (IOException e){
            System.err.println(Thread.currentThread().getName()+ ":" + e.getMessage());
        }
    }

    static void servidor() throws Exception{

        List<Socket> conexiones = new ArrayList<>();
        List<Thread> trabajadores = new ArrayList<>();

        try(ServerSocket escucha = new ServerSocket()) {
            escucha.bind(new InetSocketAddress("127.0.0.1", PUERTO));

            // Le establezco un tiempo de espera
            escucha.setSoTimeout(60_000);

            try {
                for (int i = 1; i<=MAX_CLIENTES; i++) {

                    Socket conexion;

                    try {
                        conexion = escucha.accept();
                    }catch (SocketTimeoutException e){
                        System.out.println("Fin de espera de nuevas conexiones");
                        break;
                    }

                    conexiones.add(conexion);

                    Thread trabajador = new Thread(() -> atender(conexion), "Cliente-" + i);

                    trabajadores.add(trabajador);
                    trabajador.start();
                }

                // Esperamos despues de haber aceptado las conexiones
                for (Thread trabajador : trabajadores){
                    trabajador.join(10_000);
                }
            }finally {
                // Cerramos cualquier conexión que siga abierta
                for (Socket conexion : conexiones){
                    try {
                        conexion.close();
                    }catch (IOException e){
                        System.err.println(e.getMessage());
                    }
                }

                // Solicitamos terminar las esperas simuladas
                for (Thread trabajador : trabajadores){
                    trabajador.interrupt();
                }

                // Esperamos la finalización
                for (Thread trabajador : trabajadores){
                    trabajador.join();
                }
            }
        }
    }

    static void cliente(String[] peticiones) throws IOException{
        if (peticiones.length > MAX_PETICIONES){
            throw new IllegalArgumentException("Maximo cinco peticiones");
        }

        try(Socket conexion = new Socket()) {
            conexion.connect(new InetSocketAddress("127.0.0.1", PUERTO), 3000);

            conexion.setSoTimeout(7000);

            BufferedReader entrada = lector(conexion);
            BufferedWriter salida = escritor(conexion);

            for (String peticion : peticiones){

                enviar(salida, peticion);

                String respuesta = recibir(entrada);

                if (respuesta == null){
                    throw new EOFException("Servidor cerro sin responder");
                }

                System.out.println(peticion + "->" + respuesta);

                if (peticion.equals("SALIR")){
                    break;
                }
            }
        }
    }

    public static void main(String[] args) throws Exception{
        switch (args[0]){
            case "servidor":
                servidor();
                break;
            case "cliente":
                String[] peticiones = new String[]{"SUMA 4 7", "SUMA 10 20", "SALIR"};
                cliente(peticiones);
                break;
            default:
                throw new IllegalArgumentException("Rol invalido");
        }
    }
}
