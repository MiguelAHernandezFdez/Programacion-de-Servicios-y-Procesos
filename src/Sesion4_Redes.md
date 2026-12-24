# Contenido

1) Separar y validar una petición.
2) Servicio RCP completo.

# Introducción

Hasta ahora hemos utilizado mensajes como SUMA 4 7. Hoy vamos a definir un formato más preciso.

Cada petición llevará un identificador, una operación y dos operandos, separados por una barra verticial.

r1|SUMA|4|7

* Identificador -> r1
* Operación -> SUMA
* Primer operando -> 4
* Segundo operando -> 7

r1|OK|11

r1|ERROR|NUMERO

El identificador vuelve en la respuesta. Así el cliente puede comprobar que está recibiendo una respuesta para
la petición que ha enviado.

El identificador no auténtica al servidor ni evita repetir una operación.

* split() -> Nos devuelve en un vector con varias posiciones un string dividido por las partes que nosotros
  queramos.

# Ejercicio para casa

Quiero que se añadan tres respuestas de laboratorio

r1 IDMAL

r1 DATOMAL

r1 ERRORMAL