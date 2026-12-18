
# El Muro: Sistema de Cuervos Mensajeros

## Datos del proyecto

- Alumno: Rafael Monge Pampara
- Curso: 2.º DAM
- Asignatura: Programación de Servicios y Procesos (PSP)
- Centro: PROMETEO
- Lenguaje: Kotlin

## 1. Introducción

El Muro es una aplicación inspirada en Juego de Tronos que simula un sistema de comunicación entre procesos.

El comandante se encarga de distribuir las órdenes entre diferentes maestres, que procesan las peticiones y devuelven una respuesta.

El objetivo de esta práctica es trabajar con la creación, comunicación, gestión y finalización de procesos en Kotlin.

## 2. Tecnologías utilizadas

- Kotlin
- IntelliJ IDEA
- Gradle
- JDK 21
- ProcessBuilder
- Git y GitHub

## 3. Estructura del proyecto

- Main.kt: contiene la lógica principal del programa.
- Maestre: representa cada proceso y sus canales de comunicación.
- PruebaCierre.kt: comprueba el funcionamiento del cierre forzado.
- pruebas/: contiene los archivos de órdenes.
- logs/: contiene los registros de los maestres.
- capturas/: contiene las evidencias del funcionamiento.

![Estructura del proyecto](capturas/01_estructura_proyecto.png)

## 4. Funcionamiento del programa

### 4.1. Creación y comunicación entre procesos

El comandante utiliza ProcessBuilder para lanzar los procesos de los maestres.

La comunicación se realiza mediante los canales de entrada y salida de cada proceso.

Cada maestre recibe una orden, la procesa y devuelve una respuesta al comandante.

### 4.2. Distribución mediante Round Robin

Las órdenes se distribuyen de forma rotativa entre los maestres mediante el algoritmo Round Robin.

De esta manera, se reparte el trabajo entre los diferentes procesos.

### 4.3. Gestión de errores y traiciones

Cuando un maestre recibe una casa desconocida, devuelve un mensaje de error.

Si recibe la orden TRAICION, termina con el código de salida 7.

El comandante detecta la caída del proceso y lanza un nuevo maestre para continuar con la ejecución.

### 4.4. Estadísticas y finalización

Cuando un maestre recibe la orden FIN, devuelve sus estadísticas y termina con el código de salida 0.

Al finalizar el programa, se muestra un resumen con las estadísticas de los maestres, el número de órdenes leídas y los maestres caídos.

![Ejecución del sistema](capturas/02_ejecucion_sistema.png)

## 5. Registro de logs

Cada maestre dispone de su propio archivo de log.

Estos archivos permiten consultar las órdenes procesadas, las respuestas obtenidas y los errores producidos durante la ejecución.

### Registro de respuestas correctas

![Registro de logs](capturas/03_registro_logs.png)

### Registro de errores

![Registro de errores](capturas/04_registro_errores.png)

## 6. Pruebas realizadas

### 6.1. Prueba con órdenes propias

Se ha creado un archivo adicional llamado ordenes_propias.txt para comprobar el funcionamiento del programa con diferentes órdenes.

Este archivo contiene nueve órdenes, incluyendo casas conocidas, una casa desconocida y las instrucciones FIN y TRAICION.

![Archivo de órdenes propias](capturas/05_ordenes_propias.png)

El resultado de la prueba ha sido correcto. El programa ha procesado las nueve órdenes y ha sustituido al maestre que ha terminado por traición.

![Resultado de órdenes propias](capturas/06_resultado_ordenes_propias.png)

### 6.2. Prueba de cierre forzado

Se ha creado el archivo PruebaCierre.kt para comprobar el comportamiento del sistema cuando un proceso no finaliza dentro del tiempo establecido.

El comandante espera un máximo de dos segundos antes de forzar el cierre del proceso.

Resultado obtenido:

- Resultado: ERROR sin estadisticas.
- Tiempo de espera: 2012 ms.
- Proceso activo: false.

La prueba demuestra que el proceso ha sido terminado correctamente.

![Prueba de cierre forzado](capturas/07_cierre_forzado.png)

## 7. Cómo ejecutar el proyecto

### Requisitos

- JDK 21.
- IntelliJ IDEA.
- Gradle.

### Ejecución

1. Clonar o descargar el repositorio.
2. Abrir el proyecto con IntelliJ IDEA.
3. Esperar a que Gradle cargue las dependencias.
4. Abrir Main.kt.
5. Ejecutar la función main.

Si no se proporcionan argumentos, el programa utiliza por defecto el archivo pruebas/ordenes.txt y tres maestres.

También permite recibir argumentos siguiendo este formato:

    comandar <fichero> <numMaestres>

Ejemplo con el archivo de órdenes original:

    comandar pruebas/ordenes.txt 3

Ejemplo con el archivo de órdenes propias:

    comandar pruebas/ordenes_propias.txt 3

Estos argumentos pueden introducirse en la configuración de ejecución de IntelliJ IDEA.

Para comprobar el cierre forzado, ejecutar la función main del archivo PruebaCierre.kt.

## 8. Estrategia de gestión de procesos

### 8.1. Round Robin

Las órdenes se distribuyen de forma rotativa entre los maestres.

Para ello, se utiliza la siguiente operación:

    val posicion = turno % numMaestres

Después de procesar cada orden, se incrementa la variable turno.

Por ejemplo, si existen tres maestres, las órdenes se distribuyen siguiendo esta secuencia:

    T1 -> T2 -> T3 -> T1 -> T2 -> T3

De esta manera, las órdenes se reparten de forma equilibrada entre los procesos.

### 8.2. Detección de caída

El comandante comprueba si cada proceso sigue activo mediante isAlive antes de enviarle una orden.

También detecta posibles fallos cuando el canal de comunicación se cierra sin devolver una respuesta o se produce un error de entrada o salida.

Cuando un maestre recibe la orden TRAICION, finaliza con el código de salida 7.

El comandante obtiene este código mediante exitValue() e incrementa el contador de maestres caídos.

### 8.3. Recuperación

Cuando se detecta la caída de un maestre, se cierran sus canales de comunicación y se crea un nuevo proceso mediante ProcessBuilder.

El nuevo maestre mantiene el mismo identificador que el anterior y ocupa su posición dentro de la lista de procesos.

Esto permite que el comandante continúe distribuyendo las siguientes órdenes sin detener completamente el programa.

### 8.4. Gestión de tiempos de espera

Para evitar que el comandante quede esperando indefinidamente durante el cierre de un proceso, se establece un tiempo máximo de espera de dos segundos mediante:

    maestre.proceso.waitFor(2, TimeUnit.SECONDS)

Si el proceso no termina dentro del tiempo establecido, se fuerza su cierre utilizando:

    maestre.proceso.destroyForcibly()

En este caso, se devuelve el mensaje ERROR sin estadisticas.

Finalmente, se cierran los canales de comunicación del proceso.

El límite de dos segundos se aplica a la espera de finalización del proceso, no a la lectura de todas las respuestas.

Esta estrategia ha sido comprobada mediante la prueba de cierre forzado incluida en PruebaCierre.kt.

## 9. Conclusiones

Durante esta práctica he aprendido a crear y gestionar procesos independientes mediante ProcessBuilder, utilizando sus canales de entrada y salida para establecer una comunicación entre ellos.

También he trabajado con códigos de salida, gestión de errores, distribución de tareas mediante Round Robin y registro de información en archivos de log.

Una de las partes más interesantes ha sido gestionar la caída de los procesos y permitir que el programa continúe funcionando mediante la creación de sustitutos.

Además, he comprendido la importancia de establecer tiempos de espera durante la finalización de los procesos para evitar bloqueos.

Esta práctica me ha permitido reforzar los conocimientos adquiridos en la asignatura de Programación de Servicios y Procesos.
