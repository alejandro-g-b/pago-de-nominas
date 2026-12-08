Repositorio de Alejandro García Beato para práctica "Pago de nóminas" DA2D1A. 


# Pago de Nóminas

Simulación en Java del procesamiento bancario de un fichero de pago de nóminas mediante procesos independientes y procesamiento concurrente con hilos.

## Propósito

El sistema simula el envío de un fichero de transferencias desde una empresa a su banco y su posterior procesamiento, diferenciando entre:

- **Transferencias internas**: el empleado tiene cuenta en el mismo banco (primer dígito del número de cuenta 1). Requieren validaciones (retardo de 1 segundo por operación) se abonan los importes si hay saldo y se reflejan en un fichero externo dedicado.
- **Transferencias externas**: el empleado tiene cuenta en otro banco (primer dígito del número de cuenta 2). Se descuentan del saldo de la empresa y se registran en otro fichero externo.
- **Transferencias sin saldo**: si la cuenta de la empresa no dispone de fondos suficientes, la transferencia no se paga y se registra aparte.

## Arquitectura

El proyecto se divide en tres aplicaciones dentro de sus respectivos paquetes:

1. **ApPrinc** (Programa principal):
   - Solicita por consola el nombre del fichero (por defecto transfer_data), la ruta (por defecto ./), el número de transferencias y el número de hilos.
   - Lanza primero SubApProcFT pasándole los parámetros por argumentos y después SubApGenFT pasándole los datos por su entrada estándar.
   - Si SubApGenFT falla, detiene a SubApProcFT e informa del error.
   - Muestra la salida del procesamiento y el resumen general y por hilo.

2. **SubApGenFT** (Generador del fichero de transferencias):
   - Espera un tiempo aleatorio entre 1 y 5 segundos y simula un posible fallo en la generación (30 % de probabilidad de error).
   - Recibe por entrada estándar la ruta, el nombre del fichero y el número de transferencias.
   - Crea un fichero de bloqueo (transferencias.bloqueo) antes de escribir el fichero CSV (cuenta;importe) con una pausa de 10 ms entre líneas, y elimina el bloqueo al terminar.

3. **SubApProcFT** (Procesador del fichero de transferencias):
   - Espera hasta que exista el fichero de transferencias y haya desaparecido el fichero de bloqueo.
   - Carga las transferencias en memoria y calcula un saldo inicial aleatorio para la empresa (aleatorio(1500, 2700) * Nº transferencias).
   - Procesa las transferencias en paralelo mediante un pool de hilos (ExecutorService e interfaz Runnable), asegurando que cada transferencia se procese una sola vez.
   - Genera los tres ficheros de salida en la ruta indicada (transferencias_internas.txt, transferencias_externas.txt y transferencias_sin_saldo.txt).

## Requisitos técnicos

- Configuración externa: nombres de los ficheros de salida, fichero de bloqueo y carácter delimitador (;) parametrizados en transferencias.properties.
- Constantes: valores fijos centralizados en Constantes.java.
- Concurrencia: uso obligatorio de Runnable y ExecutorService, empleando únicamente mecanismos y colecciones sincronizadas permitidas por el enunciado (sin AtomicInteger, BlockingQueue, ConcurrentHashMap, Lock, Semaphore, etc.).
- Codificación: manejo consistente de caracteres (UTF-8) entre procesos.
