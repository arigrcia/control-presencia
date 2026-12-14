# Sistema de control de presencia

Proyecto extraordinario de Ingeniería del Software II (ULPGC).

Sistema distribuido que registra las entradas y salidas de los empleados, guarda sus horarios y los compara para saber quién estuvo presente, cuánto tiempo trabajó y qué incidencias hubo. Admite jornada continua, jornada partida, turnos rotativos y guardias.

## Arquitectura del sistema

El sistema está formado por ocho aplicaciones independientes, cada una con su propio módulo Maven:

```mermaid
flowchart LR
    clockin[clock-in-client]
    query[attendance-query-client]
    schedule[schedule-client]
    tracking[tracking-service]
    attendance[attendance-service :8080]
    employee[employee-service :8081]
    building[building-service :8082]
    broker{{ActiveMQ :61616}}
    store[event-store]
    postgres[(PostgreSQL)]
    datalake[(Datalake)]

    clockin -- HTTP --> attendance
    query -- HTTP --> attendance
    schedule -- HTTP --> attendance
    tracking -- TrackingEvent --> broker
    employee -- Employee --> broker
    broker --> attendance
    broker --> store
    attendance --> postgres
    store --> datalake
```

| Aplicación | Tipo | Responsabilidad |
|---|---|---|
| `attendance-service` | Backend principal | Registra fichajes, horarios y justificaciones, y evalúa la presencia |
| `employee-service` | Backend | Da de alta empleados y publica cada alta en el broker |
| `building-service` | Backend | Da de alta y consulta los centros de trabajo |
| `event-store` | Backend | Guarda en un datalake los eventos de fichaje que pasan por el broker |
| `tracking-service` | Simulador | Simula un lector de QR que publica fichajes en el broker |
| `clock-in-client` | Frontend Swing | Registra entradas y salidas y muestra el estado actual |
| `attendance-query-client` | Frontend Swing | Consulta la presencia por empleado, periodo e incidencia |
| `schedule-client` | Frontend Swing | Define y asigna horarios, turnos y guardias |

### Comunicación

- **HTTP y JSON** entre los frontends y `attendance-service`. Los frontends no acceden a la base de datos ni calculan la presencia: solo muestran lo que devuelve el backend.
- **Eventos** a través de ActiveMQ cuando quien publica no necesita una respuesta:
   - `attendance.tracking-events`: fichajes leídos por QR. Los reciben `attendance-service` y `event-store`.
   - `attendance.employee-events`: altas de empleados. Las recibe `attendance-service`.

Las suscripciones son **duraderas**: si un servicio está parado, el broker conserva sus eventos y se los entrega cuando vuelve.

Un fichaje puede llegar por HTTP o por el broker. Los dos caminos terminan en el mismo caso de uso, `RegisterClockEventUseCase`, así que se aplican las mismas reglas.

### Persistencia

| Aplicación | Almacenamiento |
|---|---|
| `attendance-service` | PostgreSQL |
| `employee-service` | Fichero JSON Lines |
| `building-service` | Fichero JSON Lines |
| `event-store` | Datalake: un fichero por día, `datalake/in/AAAA-MM/DD.jsonl` |

Cada servicio es dueño de sus datos y ninguno lee el almacenamiento de otro.

## Arquitectura interna del backend

Los servicios siguen una **arquitectura hexagonal**. El dominio y los casos de uso no conocen HTTP, SQL, JSON ni ActiveMQ: dependen de interfaces (puertos), y los adaptadores las implementan.

En `attendance-service`:

| Paquete | Contenido | Ejemplos |
|---|---|---|
| `architecture/model` | Objetos del dominio, inmutables | `Schedule`, `ClockEvent`, `Incident` |
| `architecture/domain` | Reglas de negocio | `AttendanceEvaluator`, `ClockEventPolicy` |
| `architecture/usecases` | Acciones que ofrece la aplicación | `RegisterClockEventUseCase`, `EvaluateDayUseCase` |
| `architecture/ports` | Interfaces que necesita la aplicación | `ClockEventRepository`, `EventSubscriber` |
| `infrastructure/adapters` | Implementación de los puertos y API HTTP | `PostgresClockEventRepository`, `AttendanceApi` |
| `infrastructure` | Configuración y montaje de las piezas | `Configuration`, `Main` |

Las dependencias apuntan siempre hacia dentro: `infrastructure` conoce a `architecture`, pero no al revés. Solo `Main` decide qué adaptador concreto se usa.

Gracias a ello los adaptadores son **sustituibles**:

- `ClockEventRepository` tiene una implementación en PostgreSQL y otra en memoria, que se usa en las pruebas.
- Los frontends acceden al backend mediante un puerto (`AttendanceGateway` o `ScheduleGateway`) con una implementación HTTP y otra simulada.

### Recorrido de un fichaje

1. El empleado pulsa **Clock in** en `clock-in-client`.
2. `HttpAttendanceGateway` envía `POST /clock-events` a `attendance-service`.
3. `AttendanceApi` recibe la petición y `JsonClockEventDeserializer` la convierte en un `ClockEvent`.
4. `RegisterClockEventUseCase` comprueba que el empleado existe y `ClockEventPolicy` valida que el fichaje sea coherente con los anteriores.
5. `PostgresClockEventRepository` lo guarda.
6. Si se incumple una regla se lanza una `DomainException`, que `HttpStatusMapper` traduce a un código HTTP.

## Ejecución

### Requisitos

- Docker con Docker Compose.
- Java 26 para abrir los frontends.
- En Windows, una terminal Git Bash para ejecutar los scripts.

No hace falta instalar Maven ni PostgreSQL: los scripts compilan y arrancan todo con Docker.

### 1. Configurar la contraseña de la base de datos

```bash
cp .env.example .env
```

Después hay que cambiar el valor de `POSTGRES_PASSWORD` en `.env`. Ese fichero no se sube al repositorio.

### 2. Arrancar el backend

```bash
bash automation/start.sh
```

Arranca ActiveMQ, PostgreSQL y los cuatro servicios. Durante los primeros segundos es normal que algún servicio se reinicie mientras espera al broker.

| Servicio | Puerto |
|---|---|
| `attendance-service` | 8080 |
| `employee-service` | 8081 |
| `building-service` | 8082 |
| PostgreSQL | 5432 |
| ActiveMQ | 61616 (broker) y 8161 (consola web) |

### 3. Abrir los frontends

```bash
bash automation/run-client.sh clock-in-client
bash automation/run-client.sh attendance-query-client
bash automation/run-client.sh schedule-client
```

Cada comando genera el `.jar` del cliente y lo abre. Una vez generado también se puede abrir directamente:

```bash
java -jar applications/clock-in-client/target/clock-in-client.jar
```

El simulador del lector de QR se abre con:

```bash
bash automation/run-tracking-service.sh
```

### 4. Parar el sistema

```bash
bash automation/stop.sh
```

Los datos se conservan. Para borrarlos y volver a los datos iniciales:

```bash
docker compose down -v
```

### Datos iniciales

La primera vez que arranca PostgreSQL se cargan cuatro empleados ficticios, uno por cada tipo de horario:

| Empleado | Horario |
|---|---|
| `E001` | Oficina, jornada continua |
| `E002` | Restaurante, jornada partida |
| `E003` | Hospital, turnos rotativos |
| `E004` | Hospital, guardias |

También se cargan algunos fichajes y una justificación de ejemplo. Los edificios usados en los ejemplos son `B01` y `B02`.

### Pruebas automatizadas

```bash
bash automation/test.sh
```

Ejecuta las pruebas de los ocho módulos. GitHub Actions lanza el mismo script en cada `push`.