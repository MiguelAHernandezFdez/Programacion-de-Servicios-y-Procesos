// La barra verticial tiene un significado en las expresiones regulares.
// El segundo argumento, menos uno, conserva los campos vacíos al final.

// r1|SUMA|4| -> split("|") -> partes[0] = "r1", partes[1] = "SUMA", partes[2] = "4", partes[3] = ""
// El cuarto campo existe, pero no contiene un número. Eso nos permite distinguir un problema de cantidad de campos
// de un problema de conversión.

import java.math.BigInteger;

public class Sesion4_Redes_Grabada_Ejemplo01 {
    static String procesar(String peticion){

        // Conservamos tambien los campos vacíos
        String[] partes = peticion.split("\\|", -1);

        // Comprobamos el identificador
        boolean idValido = partes[0].matches("[A-Za-z0-9_-]{1,16}");

        // Si el ID no es válido, no lo copiamos
        String id = idValido ? partes[0] : "_";

        if (!idValido || partes.length !=4){
            return id + "|ERROR|FORMATO";
        }

        if (!partes[1].equals("SUMA")){
            return id + "|ERROR|OPERACION";
        }

        try {
            // Estas líneas son del profesor, pero asi no salta el ERRO DESBORDAMIENTO porque Long.parseLong falla
            // antes de llegar a Math.addExact.
            // Java lanza NumberFormatException y entra en el primer catch, devolviendo r6|ERROR|NUMERO.
            // El ArithmeticException (ERROR|DESBORDAMIENTO) solo saltaría si ambos operandos caben en long, pero su
            // suma se sale del rango.

            // long primero = Long.parseLong(partes[2]);
            // long segundo = Long.parseLong(partes[3]);

            // Para solucionar lo anterior y queremos distinguir texto inválido vs. número fuera de rango en el parseo:
            // parsea primero con BigInteger (o comprueba el formato con regex), y luego conviértelo a long con
            // longValueExact() (que lanza ArithmeticException si no cabe):
            long primero = new BigInteger(partes[2]).longValueExact();
            long segundo = new BigInteger(partes[3]).longValueExact();

            // Detecta si la suma se queda fuera del rango de long
            long resultado = Math.addExact(primero, segundo);
            return id + "|OK|" + resultado;
        }catch (NumberFormatException e){
            return id + "|ERROR|NUMERO";
        }catch (ArithmeticException e){
            return id + "|ERROR|DESBORDAMIENTO";
        }
    }

    public static void main(String[] args) {
        String[] peticiones = {
                "r1|SUMA|4|7",
                "r2|RESTA|8|3",
                "r3|SUMA|hola|2",
                "r4|SUMA|4|",
                "r5|SUMA|4",
                "r6|SUMA|8829862132432103154687|2"
        };

        for (String peticion:peticiones){
            System.out.println(
                    peticion + " -> " + procesar(peticion)
            );
        }
    }

}

// Todavía no hemos utilizado sockets. Estamos comprobando lo que son las posibles peticiones que debemos de realizar
// al servidor.
// Vamos a conectarlo a la lectura de una petición TCP.
