# Contenidos

1) Descomponer un incremento
2) Dos hilos y un contador inseguro
3) Porque volatile no basta
4) Forzar actualización perdida con CycleBarrier
5) Corregirla con synchronized
6) Recapitulación y ejercicio para casa

# ¿Volatile que soluciona?

Publicar cambio de manera sencilla -> Si porque da seguridad de visibilidad

Se puede incrementar un contador compartido -> NO

# Ejercicio para casa

***Contador de entradas de un museo***

1) Un museo tiene cuatro tornos de entrada
2) Cada torno se representa mediante un hilo y registra un total de 5000 entradas
3) Todos los tornos deben actualizar un único contador compartido.
