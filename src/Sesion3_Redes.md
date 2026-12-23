# Objetivo

La idea central es pasar de los servidores que llevamos haciendo es decir:

Aceptar -> atender al cliente completamente -> aceptar el siguiente

a:

Aceptar un cliente -> crear un trabajador (crear un cliente mediante hilos) -> volver a aceptar otro cliente

1) Servidor secuencial frente a un servidor concurrente
2) Crear un trabajador por conexión
3) Servicio de sumas con varias peticiones

# ¿Por qué vamos a crear un hilo por cliente?

En el servidor secuencial el mismo hilo principal aceptaba una conexión y atendía sus peticiones.

Si ese cliente tardaba en terminar, el servidor no podía pasar a atender el siguiente.

SERVIDOR SECUENCIAL

Hilo principal:

    aceptar cliente A
    atender cliente A
    terminar cliente A

SERVIDOR POR UN HILO POR CONEXION

Hilo principal:

    aceptar cliente A -> Hilo A: atienda al cliente A
    aceptar cliente B -> Hilo B: atienda al cliente B
    aceptar cliente C -> Hilo C: atienda al cliente C

El hilo principal se concentra en aceptar conexiones.

Cada trabajador recibe el socket de un cliente y se encarga de su conversación.

Así, una espera del cliente A no obliga al hilo del cliente B a esperar también.

Esto permite concurrencia, pero no significa que todos los hilos estén ejecutándose físicamente al mismo tiempo en cada instante.

# Ejercicio para casa

Realiza un servidor que pueda tener de manera simultánea un total de 50 conexiones.

