Repositorio de Alejandro García Beato para práctica "Pago de nóminas" DA2D1A. 


# Pago de nóminas

## Introducción

Se quiere simular el pago de nóminas a los empleados de una empresa realizado por una entidad bancaria.

Los bancos tienen ficheros con un formato estandarizado, llamado cuaderno 34, con los que pueden ordenar múltiples transferencias. Por tanto, una empresa que quiera pagar la nómina a sus empleados enviará un fichero de este estilo a su banco, el cual, cuando lo reciba, lo procesará y realizará las transferencias.

Para cada transferencia de una nómina a un empleado que se vaya a realizar, se pueden dar dos casos, en función de en qué banco se encuentra la cuenta del empleado al que se va a transferir:

- Transferencia interna: la cuenta de destino de la transferencia está en el mismo banco que la cuenta de origen.
- Transferencia externa: la cuenta de destino de la transferencia está en un banco diferente al de la cuenta de origen.

En ambos casos, al hacer la transferencia el banco debe restar el importe de la transferencia de la cuenta de la empresa.

- En el caso de las transferencias internas, tras algunas validaciones, se abonará el dinero a la cuenta del empleado.
- En el caso de las transferencias externas, además de restar el importe del saldo de la cuenta de la empresa, se debe escribir un fichero en un formato predefinido que luego se intercambiará con los bancos de destino del dinero.

## Requisitos funcionales

Se han de desarrollar tres aplicaciones que colaboran entre sí. Una aplicación puede estar compuesta de una o más clases.

- Una aplicación principal que invocará a las otras dos secundarias.

### Sub-Aplicación de Generación del Fichero de Transferencias (SubApGenFT)

#### Objetivo general

El objetivo de esta aplicación es crear un archivo con un formato como el que sigue:

262198823;2755.23

290035150;2522.26

127384598;2721.31

214150704;2799.61

#### Detalle

Simula la recepción de un fichero de transferencias enviado por la empresa a su banco.

Lo que debe hacer es lo siguiente:

- Se esperará un tiempo aleatorio entre 1 y 5 segundos.
- Se va a simular el caso en el que el fichero de transferencias se construyera con errores. Para ello, se generará un número aleatorio entre 1 y 100:
  - Si el número generado es menor o igual que 30, se considerará que el fichero ha sido generado con errores. En este caso, el programa terminará sin hacer nada más, produciendo un código de error.
  - Si el número generado está entre 31 y 100, el programa continúa, lo que significa que el fichero de transferencias no produjo errores en su generación.
- Recogerá de su flujo de entrada (input stream) los siguientes parámetros:
  - La ruta al fichero de datos.
  - Su nombre.
  - El número de transferencias a generar.
- Generará un fichero de transferencias, solo si no existe, en formato CSV con carácter delimitador ; (pero que pueda ser parametrizable), donde cada línea representará una transferencia. Cada línea del archivo tendrá 2 campos:
  - Cuenta bancaria del empleado: será un número natural aleatorio de 9 dígitos. El primer dígito siempre será 1 o 2 (esto también será aleatorio). Los otros 8 dígitos restantes irán del 10000000 al 99999999. Ejemplo: 135792458.
  - Importe de la nómina: será un número real aleatorio entre 1.500 y 3.000, con 2 decimales. Ejemplo: 1748.06.
- Entre la generación de una transferencia y la siguiente, el programa debe esperar 10 milisegundos.

Desglose de una línea de transferencia de ejemplo (262198823;2755.23):

- 2: tipo de la transferencia (interna o externa).
- 62198823: número de cuenta del empleado destinatario de la transferencia.
- ;: delimitador.
- 2755.23: cantidad que se va a transferir.

Si todo ha ido bien, el programa acaba con código de estado correcto. Si se produce algún error de entrada/salida en la creación del fichero, el programa acaba con código de estado de error, diferente al que se produjo anteriormente por la generación del número aleatorio.

#### Bloqueo del acceso al fichero de transferencias por parte de la SubApGenFT

Mientras se está creando el fichero de transferencias, se debe generar un archivo de bloqueo para que la SubApProcFT no se ponga a procesarlo antes de estar disponible. Así:

- Si no existe un fichero de transferencias, la SubApProcFT tiene que esperar indefinidamente.
- La SubApGenFT, justo antes de empezar a crear el fichero de transferencias, crea un fichero de bloqueo. A continuación, crea (rellena con transferencias) el fichero de transferencias y, por último, elimina el fichero de bloqueo.
- La SubApProcFT solo puede empezar a trabajar si existe el fichero de transferencias, pero ya no el de bloqueo.
- Si la SubApGenFT falla, la ApPrinc tiene que detener ("matar") a la SubApProcFT.

### Sub-Aplicación de Procesamiento del fichero de transferencias (SubApProcFT)

#### Objetivo general

Varios hilos leen simultáneamente del archivo de transferencias creado por la SubApGenFT, procesándolas en paralelo. Todos los hilos hacen una serie de operaciones con cada transferencia que les toca procesar. Se van generando tres archivos que contendrán información de las transferencias procesadas.

#### Detalle

Simula un programa dentro de las aplicaciones del banco que se está ejecutando continuamente (un demonio) y, cuando llega un fichero de transferencias, lo procesa.

Recogerá por sus argumentos de entrada los siguientes parámetros:

- La ruta al fichero de datos.
- Su nombre.
- El número de transferencias a procesar (las que debe haber en el fichero).
- El número de hilos con los que procesar el fichero.

Si la generación del fichero fue correcta, el programa debe procesarlo con las siguientes condiciones:

- Se leerá el fichero a memoria, a una colección de transferencias.
- Habrá varios hilos que procesarán esa colección en paralelo (tantos hilos como indique el usuario).
- Se obtendrá un valor inicial aleatorio para el saldo de la cuenta de la empresa. Este saldo se obtiene multiplicando un número real aleatorio entre 1.500 y 2.700 con 2 decimales, por el número de transferencias:
  Saldo cuenta empresa = aleatorio (1500, 2700) x Nº Transferencias
  Al ser este valor aleatorio, en algunas ejecuciones del programa podría no haber suficiente dinero para acometer todas las transferencias.
- Se irán procesando las transferencias con la siguiente lógica:
  - Se debe tener especial cuidado en que una transferencia se debe procesar una única vez.
  - Una transferencia se considerará como interna o externa en función del primer dígito de la cuenta:
    - Si empieza por 1 -> transferencia interna.
    - Si empieza por 2 -> transferencia externa.
  - Las transferencias procesadas se grabarán en ficheros, cada una en un único fichero. Habrá 3 ficheros:
    - Uno de transferencias internas.
    - Otro de transferencias externas.
    - Otro de transferencias sin saldo.
  - Toda transferencia, sea interna o externa, que no se haya podido pagar, se grabará en el archivo de transferencias sin saldo.
  - Estos ficheros se generarán en la ubicación (ruta) que indicó el usuario para crear el fichero de transferencias.
  - En el procesamiento de cada transferencia interna, se introducirá un retardo de 1 segundo, que simula las validaciones realizadas en el banco.
  - Cada hilo llevará ciertas cuentas:
    - La suma del importe total de las transferencias que ha procesado. Cuando un hilo procesa una transferencia, pero no hay saldo para pagarla, el importe lo contabilizará también, porque el hilo ha procesado la transferencia.
    - El número de transferencias internas que ha procesado.
    - El número de transferencias externas que ha procesado.
    - El número de transferencias sin saldo que ha procesado.
- Los hilos se detendrán cuando se hayan procesado todas las transferencias del archivo.
- Se deben cerrar los archivos abiertos una vez que los hilos hayan detenido su actividad.

### Programa principal (ApPrinc)

#### Objetivo general

Pedir datos al usuario, lanzar la SubApProcFT y, si no ha fallado, lanzar la SubApGenFT. Informar al usuario de cómo ha resultado el proceso.

#### Detalle

Debe hacer lo siguiente:

- Preguntar al usuario los siguientes parámetros:
  - El nombre del fichero de transferencias.
  - Su ruta.
  - El número de transferencias a generar.
  - El número de hilos encargados de procesar el fichero.
- En las dos primeras preguntas, si el usuario no escribe nada y simplemente pulsa enter, se usará un valor por defecto:
  - Nombre del fichero de transferencias -> transfer_data
  - Ruta al fichero -> ./
- Arrancará en primer lugar la SubApProcFT, que procesa el fichero de transferencias, pasándole toda la información que necesite. Este programa, al ser lanzado, no tendrá aún un fichero de transferencias a procesar, así que se quedará esperando a que se cree.
- La ApPrinc le pasa la información que requiere a la SubApProcFT por sus argumentos de entrada.
- Arrancará en segundo lugar la SubApGenFT, que genera el fichero de transferencias, pasándole toda la información que necesite por su entrada estándar.
- Si la SubApGenFT fallase por cualquier motivo:
  - Debe devolver un código de error a la ApPrinc para poder informar al usuario de la situación.
  - La ApPrinc debe detener a la SubApProcFT.
- Leerá los flujos enviados por la SubApProcFT para que el usuario pueda ver las acciones realizadas.
- Finalmente informará al usuario del trabajo realizado, a saber:
  - Nº total de transferencias procesadas.
  - Cantidad total de dinero procesado, es decir, la suma del importe de todas las transferencias procesadas.
  - Cantidad total de dinero pagado, es decir, la suma del importe de todas las transferencias procesadas que se pudieron pagar. Aquí hay que excluir aquellas para las que no había saldo en la cuenta.
  - Nº total de transferencias internas procesadas.
  - Nº total de transferencias externas procesadas.
  - Nº total de transferencias sin saldo procesadas.
  - Y por cada hilo:
    - Nº de transferencias procesadas.
    - Cantidad de dinero procesado.
    - Cantidad de dinero pagado.
    - Nº de transferencias internas procesadas.
    - Nº de transferencias externas procesadas.
    - Nº de transferencias sin saldo procesadas.

### Ficheros generados

- Por la SubApGenFT:
  - El fichero con el nombre que decide el usuario.
- Por SubApProcFT:
  - transferencias_internas.txt
  - transferencias_externas.txt
  - transferencias_sin_saldo.txt

## Requisitos adicionales

1. Cargar el nombre de los archivos desde un archivo de propiedades llamado transferencias.properties. Los nombres de los archivos que hay que parametrizar son:
   - transferencias_internas.txt
   - transferencias_externas.txt
   - transferencias_sin_saldo.txt
   - transferencias.bloqueo
   El carácter delimitador, ; por defecto, también se debe poder cargar desde el archivo de propiedades.
2. Cada uno de los programas tendrá una serie de posibles salidas, que significarán distintas cosas. Se debe documentar estas salidas.
   Ejemplo en ApPrinc:
   - 0: terminó correctamente.
   - -1: falló el proceso de procesamiento del fichero de transferencias.
   - -2: falló el proceso de generación del fichero de transferencias.
3. La aplicación tiene que manejar correctamente el paso de cadenas que puedan contener caracteres no del alfabeto anglosajón, como letras con tilde (á, é...), letras con diéresis (ü), de un programa a otro. Esto no suele dar problemas en Linux, pero sí en Windows. Se recomienda el uso de una codificación de caracteres compatible (UTF-8).

## Línea temporal en una ejecución correcta

1. Se lanza la ApPrinc.
2. La ApPrinc pide datos al usuario (nombre de fichero de transferencias, su ruta, número de transferencias y número de hilos).
3. La ApPrinc lanza la SubApProcFT, pasándole los datos que necesita para funcionar.
4. La SubApProcFT comprueba si existe un fichero de transferencias:
   - Si no existe, repite la comprobación un tiempo después (ej. 1 segundo después), así indefinidamente.
   - Si existiera (porque se ha creado "a mano" y se ha dejado en el directorio indicado), se salta al punto 6.
5. Si el fichero de transferencias no existía:
   - La ApPrinc lanza la SubApGenFT, pasándole los datos que necesita para funcionar.
   - La SubApGenFT crea el fichero de transferencias, evitando que la SubApProcFT lo lea hasta que haya terminado de crearlo, usando el fichero de bloqueo.
   - Cuando la SubApGenFT ha terminado de crear el fichero de transferencias, elimina el fichero de bloqueo y termina.
6. La SubApProcFT se pone a procesar transferencias y a generar los archivos de salida:
   - transferencias_internas.txt
   - transferencias_externas.txt
   - transferencias_sin_saldo.txt
7. La SubApProcFT devuelve a la ApPrinc la información que necesita para generar el informe y termina. También se podría imprimir directamente en la SubApProcFT.
8. La ApPrinc imprime el informe final (si no se ha hecho en la SubApProcFT) y terminar.

## Requisitos en la programación

1. Toda clase irá dentro de algún paquete. Puede haber, eso sí, paquetes anidados.
2. Los valores constantes (ej. private static final DELIMITADOR = ";";) se guardarán en uno o más archivos externos (Constantes.java).
3. Se introducirán comentarios en el código, ya sean de bloque, ya sean de línea:
   - Al principio de cada clase, justo antes de la declaración de la clase, se escribirá un comentario de bloque que describa qué hace la clase, los parámetros que recibe y las salidas que produce.
   - Antes de todo método, explicando qué hace, qué parámetros recibe y qué devuelve.
   - Junto a cada línea o líneas de código que puedan resultar confusas.
4. Todas las clases que contengan código que se quiera ejecutar concurrentemente deben implementar la interfaz Runnable.
5. Se utilizará ExecutorService para crear un pool de hilos.
6. No se permite utilizar clases, interfaces o métodos de gestión de concurrencia que no se hayan manejado regularmente en clase (véase el Anexo I). Algunas de las clases que no se pueden usar en esta práctica son AtomicInteger, BlockingQueue, ConcurrentHashMap, Semaphore, Lock, ReentrantLock, ReentrantReadWriteLock, Condition, etc.

