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
| `schedule-client` | Frontend Swing | Define, asigna y consulta horarios, turnos y guardias |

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

En Windows conviene clonar el repositorio en una carpeta con una ruta corta, porque algunos ficheros tienen rutas largas. Si Git muestra `Filename too long`, se soluciona con:

```bash
git config --global core.longpaths true
```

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

Arranca ActiveMQ, PostgreSQL y los cuatro servicios. Durante los primeros segundos los servicios esperan a que el broker esté listo.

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

## Tipos de horario

Todos los horarios implementan la interfaz `Schedule`, con un único método: `calculatePeriods(date)`, que devuelve los periodos en los que el empleado debe trabajar ese día. Cada tipo aplica sus propias reglas, así que `AttendanceEvaluator` no necesita saber qué tipo está evaluando.

| Tipo | Clase | Ejemplo | Regla |
|---|---|---|---|
| Corrido | `ContinuousSchedule` | Oficina | Un tramo en los días laborables |
| Partido | `SplitSchedule` | Restaurante | Dos tramos en los días laborables |
| Turno rotativo | `RotatingShiftSchedule` | Hospital | Un ciclo de días que se repite |
| Guardia | `OnCallSchedule` | Hospital | Fechas concretas, con hora de inicio y duración |

### Corrido

Oficina de lunes a viernes, de 08:00 a 15:00:

```json
{
  "type": "Continuous",
  "slot": {"start": "08:00", "end": "15:00"},
  "workingDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"]
}
```

### Partido

Restaurante de martes a domingo, con servicio de mediodía y de noche:

```json
{
  "type": "Split",
  "firstSlot": {"start": "10:00", "end": "14:00"},
  "secondSlot": {"start": "19:00", "end": "23:00"},
  "workingDays": ["TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"]
}
```

### Turno rotativo

Hospital con un ciclo de mañana, tarde, noche y dos días libres. Cada `null` es un día libre:

```json
{
  "type": "RotatingShift",
  "cycleStart": "2026-12-01",
  "cycle": [
    {"start": "07:00", "end": "15:00"},
    {"start": "15:00", "end": "23:00"},
    {"start": "23:00", "end": "07:00"},
    null,
    null
  ]
}
```

### Guardia

Guardias de 12 horas que empiezan a las 20:00 en fechas concretas. La duración usa el formato ISO 8601:

```json
{
  "type": "OnCall",
  "start": "20:00",
  "length": "PT12H",
  "dutyDates": ["2026-12-11", "2026-12-18"]
}
```

### Asignación y turnos de noche

Un horario se asigna a un empleado durante un periodo. Si varios horarios cubren el mismo día, se aplica el último asignado.

Las asignaciones no se borran ni se sobrescriben: se consultan en el orden en que se hicieron, con el botón **Show** de `schedule-client` o con `GET /employees/:employee/schedules`. Así queda el historial de cambios de horario de cada empleado.

Los turnos y guardias que terminan al día siguiente pertenecen al día en que empiezan: la salida de la mañana siguiente se cuenta en ese día.

## Cálculo de la presencia

`AttendanceEvaluator` compara los periodos del horario con los fichajes y devuelve, para cada día, un estado, los minutos esperados, los minutos trabajados y las incidencias.

| Estado | Significado |
|---|---|
| `Present` | Hay fichajes ese día |
| `Absent` | Debía trabajar y no hay fichajes |
| `DayOff` | No le toca trabajar |
| `Holiday` | Es festivo y no hay fichajes |

| Incidencia | Cuándo aparece |
|---|---|
| `LateArrival` | Entra después de la hora de inicio más la tolerancia |
| `EarlyDeparture` | Sale antes de la hora de fin menos la tolerancia |
| `Absence` | No hay fichajes en uno de los periodos del horario |
| `MissingClockOut` | Hay una entrada sin salida |

La tolerancia es de 5 minutos y se cambia en `configuration.json`.

En cada periodo, el retraso se mira en la primera entrada y la salida anticipada en la última salida. Una pausa intermedia resta minutos trabajados, pero no es una incidencia.

## Modelo de datos

| Concepto | Clase | Persistencia |
|---|---|---|
| Persona | `Employee` | Tabla `employees` |
| Fichaje | `ClockEvent` | Tabla `clock_events` |
| Horario | `Schedule` y sus cuatro tipos | Columna `schedule` de `employee_schedules` |
| Asignación | `EmployeeSchedule` | Tabla `employee_schedules` |
| Tramo horario | `TimeSlot` | Dentro del horario |
| Turno | `RotatingShiftSchedule` | Dentro del horario |
| Guardia | `OnCallSchedule` | Dentro del horario |
| Justificación | `Justification` | Tabla `justifications` |
| Festivo | `Holiday` | `configuration.json` |
| Incidencia | `Incident` | No se guarda: se calcula en cada consulta |

```mermaid
erDiagram
    employees ||--o{ clock_events : "registra"
    employees ||--o{ employee_schedules : "tiene asignados"
    employees ||--o{ justifications : "aporta"
    employees {
        varchar id PK
        varchar name
    }
    clock_events {
        bigserial id PK
        varchar employee FK
        varchar building
        varchar source
        timestamp time
        varchar type
    }
    employee_schedules {
        bigserial id PK
        varchar employee FK
        jsonb schedule
        date period_start
        date period_end
    }
    justifications {
        bigserial id PK
        varchar employee FK
        date date
        varchar reason
    }
```

El horario se guarda como JSONB porque cada tipo tiene datos distintos y siempre se lee completo. Las incidencias no se guardan para que una justificación o un horario nuevo se apliquen en la siguiente consulta, sin datos desfasados.

## Contrato HTTP

Todas las peticiones y respuestas usan JSON. Las altas devuelven `201` con `{"status":"created"}` y las consultas devuelven `200`.

### attendance-service (8080)

| Método y ruta | Operación |
|---|---|
| `POST /clock-events` | Registrar un fichaje |
| `GET /employees/:employee/clock-events?date=` | Consultar los fichajes de un día |
| `GET /employees/:employee/schedules` | Consultar los horarios asignados |
| `POST /employees/:employee/schedules` | Asignar un horario |
| `GET /employees/:employee/justifications` | Consultar las justificaciones |
| `POST /employees/:employee/justifications` | Justificar un día |
| `GET /employees/:employee/evaluations/:date` | Evaluar un día |
| `GET /employees/:employee/evaluations?from=&to=` | Evaluar un periodo de hasta 366 días |

**Registrar un fichaje.** `ts` es la fecha y hora en UTC, `ss` es el sistema de origen y `type` es `In` u `Out`:

```json
{"ts": "2026-12-07T08:12:00Z", "ss": "clock-in-client", "employee": "E001", "building": "B01", "type": "In"}
```

**Asignar un horario.** `schedule` es cualquiera de los cuatro tipos anteriores:

```json
{
  "schedule": {
    "type": "Continuous",
    "slot": {"start": "08:00", "end": "15:00"},
    "workingDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"]
  },
  "start": "2026-12-01",
  "end": "2027-06-30"
}
```

**Justificar un día:**

```json
{"date": "2026-12-09", "reason": "Medical appointment"}
```

**Respuesta con los fichajes de un día**, en hora local:

```json
[
  {"employee": "E001", "building": "B01", "source": "qr-reader-01", "time": "2026-12-07T08:12", "type": "In"},
  {"employee": "E001", "building": "B01", "source": "qr-reader-01", "time": "2026-12-07T15:00", "type": "Out"}
]
```

**Respuesta con los horarios asignados**, en el orden en que se asignaron y con el mismo formato que se usa para asignarlos:

```json
[
  {
    "schedule": {
      "type": "Continuous",
      "slot": {"start": "08:00", "end": "15:00"},
      "workingDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"]
    },
    "start": "2026-12-01",
    "end": "2027-06-30"
  }
]
```

**Respuesta con las justificaciones:**

```json
[
  {"date": "2026-12-09", "reason": "Medical appointment"}
]
```

**Respuesta de la evaluación de un día.** La evaluación de un periodo devuelve una lista con este mismo formato:

```json
{
  "employee": "E001",
  "date": "2026-12-07",
  "status": "Present",
  "expectedMinutes": 420,
  "workedMinutes": 408,
  "incidents": [
    {"type": "LateArrival", "time": "2026-12-07T08:12", "justified": false}
  ]
}
```

### employee-service (8081) y building-service (8082)

| Método y ruta | Operación |
|---|---|
| `GET /employees` | Listar los empleados |
| `GET /employees/:employee` | Consultar un empleado |
| `POST /employees` | Dar de alta un empleado |
| `GET /buildings` | Listar los edificios |
| `GET /buildings/:building` | Consultar un edificio |
| `POST /buildings` | Dar de alta un edificio |

El cuerpo de las altas y los elementos de las consultas tienen el mismo formato:

```json
{"id": "E005", "name": "New Test Employee"}
```

### Errores

Todos los errores tienen el mismo formato:

```json
{"error": "DuplicateClockEvent", "message": "Duplicate clock event of type In"}
```

| Código | Error | Motivo |
|---|---|---|
| 400 | `IncompleteData` | Falta un dato obligatorio |
| 400 | `InvalidRequest` | El JSON está mal formado o un valor no es válido |
| 404 | `EmployeeNotFound`, `BuildingNotFound` | El empleado o el edificio no existe |
| 404 | `ScheduleNotAssigned` | El empleado no tiene ningún horario |
| 409 | `DuplicateClockEvent` | Dos entradas o dos salidas seguidas |
| 409 | `InconsistentClockEvent` | Salida sin entrada previa, o fichaje anterior al último |
| 409 | `DuplicateEmployee`, `DuplicateBuilding` | Ya existe uno con ese identificador |
| 422 | `DateOutOfRange` | Ningún horario del empleado cubre esa fecha, o el periodo pedido supera los 366 días |

## Idea propia: incidencias justificadas y calendario de festivos

Comparar un horario con unos fichajes no basta para saber si alguien ha incumplido. Sin más información, el sistema trataría igual una falta sin avisar, una cita médica y un día festivo.

**Incidencias justificadas.** Se puede registrar el motivo de un día con `POST /employees/:employee/justifications`. Las incidencias de ese día no desaparecen: se siguen mostrando, marcadas como justificadas. Así se distingue una falta de una ausencia con motivo sin perder información.

**Calendario de festivos.** En un festivo no se espera jornada, así que no se generan ausencias ni minutos pendientes. Si alguien trabaja ese día, sus fichajes se cuentan igualmente. Los festivos se definen en `configuration.json`, sin cambiar el código.

Las dos reglas están en `AttendanceEvaluator`, junto al resto del cálculo de la presencia. Los datos iniciales incluyen un ejemplo de cada una para `E001`: el festivo del 8 de diciembre y la cita médica del día 9.

Encaja con el trabajo porque completa su objetivo principal, que es evaluar el cumplimiento del horario, con dos situaciones que se dan en cualquier organización.

## Capturas

### Registro de asistencia

Fichaje de entrada y estado actual del empleado:

![Registro de una entrada](docs/screenshots/clock-in.png)

El backend rechaza una segunda entrada seguida y el cliente muestra el motivo:

![Fichaje duplicado rechazado](docs/screenshots/clock-in-duplicate.png)

### Consulta de presencia

Consulta de un periodo, con el estado, los minutos y las incidencias de cada día:

![Consulta de un periodo](docs/screenshots/attendance-query.png)

La misma consulta filtrada por ausencias:

![Consulta filtrada por ausencias](docs/screenshots/attendance-query-absences.png)

### Definición de horarios

Horario partido:

![Asignación de un horario partido](docs/screenshots/schedule-split.png)

Turno rotativo:

![Definición de un turno rotativo](docs/screenshots/schedule-rotating-shift.png)

Guardia:

![Definición de una guardia](docs/screenshots/schedule-on-call.png)

### Servicios y pruebas automatizadas

Servicios en ejecución con Docker:

![Servicios en Docker](docs/screenshots/docker-services.png)

Ejecuciones del workflow de pruebas en GitHub Actions:

![Workflow de pruebas](docs/screenshots/github-actions.png)

## Verificación

### Pruebas automatizadas

| Módulo | Pruebas |
|---|---|
| `attendance-service` | 92 |
| `schedule-client` | 17 |
| `employee-service` | 10 |
| `building-service` | 10 |
| `clock-in-client` | 7 |
| `attendance-query-client` | 7 |
| `tracking-service` | 5 |
| `event-store` | 2 |
| **Total** | **150** |

Las pruebas del dominio y de los casos de uso utilizan repositorios en memoria, sin base de datos ni broker.

### Comprobaciones manuales

Realizadas sobre una copia limpia del repositorio, arrancada con Docker:

| Comprobación | Resultado |
|---|---|
| Entrada y salida correctas | `201` y fichajes guardados con su origen |
| Entrada con retraso | Incidencia `LateArrival` |
| Salida antes de tiempo | Incidencia `EarlyDeparture` |
| Pausa a mitad de jornada | Menos minutos trabajados, sin incidencias |
| Entrada sin salida | Incidencia `MissingClockOut` |
| Guardia de 20:00 a 08:00 | 720 minutos asignados al día en que empieza |
| Horario partido sin fichajes | Una ausencia por cada tramo |
| Consulta de un periodo con festivo y día justificado | `Holiday` y ausencia justificada |
| Empleado inexistente | `404 EmployeeNotFound` |
| Fichaje duplicado | `409 DuplicateClockEvent` |
| Salida sin entrada previa | `409 InconsistentClockEvent` |
| Empleado sin horario | `404 ScheduleNotAssigned` |
| Petición vacía o sin un campo obligatorio | `400 IncompleteData` |
| Alta de un empleado en `employee-service` | Llega a `attendance-service` a través del broker |
| Alta de un empleado con `attendance-service` parado | Llega cuando el servicio vuelve a arrancar |
| Reinicio del broker | Los servicios se reconectan solos |
| Reinicio de la base de datos y los servicios | Se conservan fichajes, horarios, empleados y edificios |

## Límites conocidos

- **Reglas de cómputo.** Los días futuros se evalúan como ausencias, porque todavía no tienen fichajes. La tolerancia es la misma para todos los horarios.
- **Incidencias.** Una justificación cubre el día completo, no unas horas. Se añade y se consulta mediante la API: ningún frontend tiene una pantalla para hacerlo. Mientras un empleado sigue dentro, su día aparece con `MissingClockOut`.
- **Turnos de noche en `clock-in-client`.** El estado se calcula con los fichajes del día actual, así que después de medianoche no muestra la entrada de la noche anterior. La salida se registra correctamente.
- **Concurrencia.** Dos fichajes simultáneos del mismo empleado podrían guardarse los dos, porque la validación y el guardado no se hacen en una única transacción.
- **Seguridad y permisos.** No hay usuarios ni autenticación: cualquiera con acceso a la API puede fichar, consultar o asignar horarios.
- **Edificios.** `attendance-service` guarda el edificio del fichaje sin comprobar que exista en `building-service`.
- **Longitud de los textos.** No se valida antes de guardar: un texto más largo que su columna provoca un error `500`.
- **Datos iniciales.** Los cuatro empleados de ejemplo están en `attendance-service`, pero no en `employee-service`, que empieza vacío.
- **Datalake.** Solo contiene los fichajes que pasan por el broker, no los que llegan por HTTP.

## Dependencias

| Dependencia | Versión | Uso |
|---|---|---|
| JDK | 26 | Todos los módulos |
| Gson | 2.15.0 | JSON |
| Spark Java | 2.9.4 | API HTTP |
| ActiveMQ Classic | 6.2.0 | Broker y cliente |
| PostgreSQL | 18 | Base de datos |
| PostgreSQL JDBC | 42.7.11 | Acceso a la base de datos |
| JUnit | 6.1.3 | Pruebas |
| AssertJ | 3.27.7 | Pruebas |
| Maven Shade Plugin | 3.6.1 | `.jar` ejecutable de los frontends |