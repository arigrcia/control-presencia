# Sistema de control de presencia

Proyecto de Ingeniería del Software II (ULPGC). Sistema distribuido que registra los fichajes de entrada y salida de los empleados, los guarda de forma trazable y, a partir de los horarios asignados, permite consultar la presencia y las incidencias.

## Arquitectura

El sistema está formado por servicios independientes que se comunican mediante eventos a través de un broker **ActiveMQ** (tópico `attendance.tracking-events`).

```
tracking-service  ──(TrackingEvent en JSON)──▶  ActiveMQ  ──▶  event-store  ──▶  datalake/in/AAAA-MM/DD.jsonl
```

Cada servicio es un módulo Maven independiente que sigue una **arquitectura hexagonal**:

- `architecture/model`: los datos del dominio.
- `architecture/ports`: las interfaces que necesita la aplicación (`in` para entrada, `out` para salida y `processing` para procesamiento).
- `architecture/usecases`: las acciones de la aplicación.
- `infrastructure/adapters`: las implementaciones concretas de los puertos, agrupadas por tecnología (`activemq`, `json`, `qr`, `datalake`, `mock`, etc.).
- `infrastructure`: `Main` (montaje de las piezas) y `Configuration`.

## Servicios

### tracking-service

Simula el dispositivo de fichaje. Cada vez que se pulsa el botón **Clock in**:

1. `MockDeviceReader` devuelve el texto leído de un QR con el formato `empleado;edificio;tipo` (por ejemplo `E001;B01;In`).
2. `QrTrackingEventDeserializer` lo convierte en un `TrackingEvent` con la fecha (`ts`) y el origen (`ss`) del fichaje.
3. `ActiveMqEventPublisher` lo publica en el tópico en formato JSON, y `LoggingEventPublisher` deja constancia por consola (patrón Decorator).

Ejemplo de evento publicado:

```json
{"ts":"2026-12-04T08:00:00Z","ss":"qr-reader-01","building":"B01","employee":"E001","type":"In"}
```

### event-store

Se suscribe al tópico con una **suscripción duradera**: si el servicio está detenido, el broker le guarda los eventos y se los entrega al volver. Cada evento se añade, sin modificarlo, como una línea del fichero de su día:

```
datalake/in/2026-12/04.jsonl
```

Así queda un historial completo e inalterable de todos los fichajes (trazabilidad).

## Ejecución

Requisitos: Java 26, Maven y Docker.

1. Arrancar el broker y el event-store:
   ```
   docker compose up -d --build
   ```
2. Ejecutar `Main` del módulo `tracking-service` desde el IDE y pulsar **Clock in**.
3. Comprobar el evento guardado en `datalake/in/AAAA-MM/DD.jsonl`.

La consola web de ActiveMQ está disponible en `http://localhost:8161`.

El `tracking-service` se ejecuta fuera de Docker porque abre una ventana (Swing) que simula el dispositivo de fichaje.