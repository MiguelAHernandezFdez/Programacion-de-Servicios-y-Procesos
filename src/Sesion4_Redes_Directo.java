import java.io.*;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Sesion4_Redes_Directo {
    private static final int PUERTO = 5004;
    private static final int MAX_CLIENTES = 6;

    private static final int MAX_LONGITUD = 256;

    static boolean idValido(String id){
        // Entre 1 y 16 letras, numeros, guiones o guiones bajos
        return id.matches("[A-Za-z0-9_-]{1,16}");
    }

    static String procesar(String peticion) throws InterruptedException{
        String[] partes = peticion.split("\\|", -1);

        boolean valido = idValido(partes[0]);
        String id = valido ? partes[0] : "_";

        if (!valido || partes.length < 2){
            return id + "|ERROR|FORMATO";
        }

        if (partes.length == 2){
            switch (partes[1]){
                case "LENTO":
                    Thread.sleep(4000);
                    return id + "|OK|0";
                case "ROTO":
                    return "respuesta-rota";
                case "CORTAR":
                    return null;
                case "IDMAL":
                    return "otro|OK|0";
                case "DATOMAL":
                    return id + "|OK|HOLA";
                case "ERRORMAL":
                    return id + "|ERROR|DESCONOCIDO";
            }
        }

        if (partes.length!=4){
            return id + "|ERROR|FORMATO";
        }

        if (!partes[1].equals("SUMA") && !partes[1].equals("RESTA")){
            return id + "|ERROR|OPERACION";
        }

        try {
            long primero = Long.parseLong(partes[2]);
            long segundo = Long.parseLong(partes[3]);
            long resultado = 0;
            if (partes[1].equals("SUMA")){
                // Detecta si la suma se queda fuera del rango de long
                resultado = Math.addExact(primero, segundo);
            }else {
                resultado = Math.subtractExact(primero, segundo);
            }
            return id + "|OK|" + resultado;
        }catch (NumberFormatException e){
            return id + "|ERROR|NUMERO";
        }catch (ArithmeticException e){
            return id + "|ERROR|DESBORDAMIENTO";
        }
    }

    static BufferedReader lector(Socket conexion) throws IOException {
        return new BufferedReader(
                new InputStreamReader(
                        conexion.getInputStream(), StandardCharsets.UTF_8));
    }

    static BufferedWriter escritor(Socket conexion) throws IOException{
        return new BufferedWriter(
                new OutputStreamWriter(
                        conexion.getOutputStream(), StandardCharsets.UTF_8) );
    }

    static void enviar(BufferedWriter salida, String texto) throws IOException{
        if (texto.length() > MAX_LONGITUD || texto.contains("\n") || texto.contains("\r")){
            throw new IOException("Mensaje no permitido");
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

        return null;
    }

    static void atender(Socket conexion){
        try(conexion) {
            conexion.setSoTimeout(5000);

            BufferedReader entrada = lector(conexion);
            BufferedWriter salida = escritor(conexion);

            String peticion = recibir(entrada);

            if (peticion == null){
                throw new EOFException("Cliente cerro");
            }

            System.out.println("Recibe: " + peticion);
            String respuesta = procesar(peticion);
            if (respuesta != null){
                enviar(salida, respuesta);
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }catch (IOException e){
            System.out.println("ERROR");
        }
    }

    static void cliente(String peticion) throws IOException{
        String id = peticion.split("\\|", -1)[0];

        if (!idValido(id)){
            throw new IllegalArgumentException("ID invalido");
        }

        try(
                Socket conexion = new Socket()
        ) {
            conexion.connect(new InetSocketAddress("127.0.0.1", PUERTO), 3000);

            enviar(escritor(conexion), peticion);

            String respuesta = recibir(lector(conexion));

            System.out.println("RESPUESTA: " + respuesta);
        }
    }

    static void servidor() throws Exception{

        List<Socket> conexiones = new ArrayList<>();
        List<Thread> trabajadores = new ArrayList<>();

        try(ServerSocket escucha = new ServerSocket()) {
            escucha.bind(new InetSocketAddress("127.0.0.1", PUERTO));


            for (int i = 1; i<=MAX_CLIENTES; i++){
                Socket conexion;

                try {
                    conexion = escucha.accept();
                    conexiones.add(conexion);
                    Thread trabajador = new Thread(
                            () -> atender(conexion), "Cliente-" + i
                    );
                    trabajadores.add(trabajador);
                    trabajador.start();
                }catch (SocketTimeoutException e){
                    break;
                }
            }

            for (Thread trabajador : trabajadores){
                trabajador.join();
            }

        }
    }

    public static void main(String[] args) throws Exception{
        switch (args[0]){
            case "servidor":
                servidor();
                break;
            case "cliente":
                cliente(args[1]);
                break;
            default:
                throw new IllegalArgumentException("Rol invalido");
        }
    }
}
