# Contenidos

1) Ejemplo 1: una cola de dos plazas, sin hilos
2) Ejemplo 2: un productor, un consumidor y un mensaje de fin
3) Ejemplo 3: dos consumidores y un resumen compartido

Productor - pone datos -> [cola de dos plazas] - saca datos -> Consumidor

* Productor: Crea los datos e introduce la cola.
* Consumidor: Extrae un dato y lo procesa. Al extraerlo ese dato ya no está disponible para otro consumidor.
* Capacidad: Es el número máximo de elementos que pueden estar en la cola a la vez. Una cola de dos plazas puede transportar diez datos a lo largo de la ejecución.

# ¿Como creamos una cola en Java?

ArrayBlockingQueue(número de hilos que pueden entrar en esta cola o, si lo entendéis mejor, el número de hilos que pueden compartir un mismo recurso)

* offer(dato) -> si la cola esta llena, devuelve un FALSE.
* poll() -> si la cola esta vacía, devuelve un null.
* put(dato) -> si la cola está llena, espera a que haya espacio.
* take() -> si la cola está vacía, espera a que haya un dato.

# Ejercicio para casa

Un productor introduce seis pedidos en una cola de dos.
Dos trabajadores que retiran los pedidos y preparan sus unidades.
Al final, el programa muestra cuantos pedidos se han preparado y cuantas unidades suman entre todos.