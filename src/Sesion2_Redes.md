# Contenidos

1) Repaso: cliente, servidor, Socket y protocolo.
2) Enviar varias frases desde una misma conexión.
3) Servidor de sumas con un máximo de 5 peticiones.

Vamos a trabajar con dos programas, que en realidad podemos verlo como procesos: un cliente que hace peticiones y un servidor que es el que responde.

El servidor abre un puerto y siempre espera una conexión, Y el cliente se conecta a ese puerto.
Una vez conectados ambos pueden escribir y leer datos mediante sockets.

* ServerSocket: sirve para aceptar conexiones.
* Socket: es el que devuelve accept con true y sirve para intercambiar datos con ese cliente.

El protocolo que utilizamos durante estas conexiones es el TCP, transporta una secuencia de 1 y 0.
Nosotros lo que hacemos es representar cada mensaje como texto UTF-8 terminado con un salto de línea.

Asi, el receptor puede utilizar readLine() para saber donde acabo el mensaje.

* Dirección -> 127.0.0.1
* Puerto -> 5002
* Codificación -> UTF-8
* Separación de mensajes -> Una línea por mensaje.

Una conexión persistente significa que no abrimos un socket nuevo para cada conexión. Reutilizamos el que ya tenemos creado.

# Ejercicio para casa

Añade a este servidor o partiendo del código de este servidor, implementa SUMA, RESTA y MULTIPLICA.