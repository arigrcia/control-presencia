package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.ClockEventDeserializer;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AddJustificationUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluateDayUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluatePeriodUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListClockEventsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListEmployeeSchedulesUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListJustificationsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.RegisterClockEventUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ClockEventSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.DailyEvaluationSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JustificationSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ScheduleSerializer;
import spark.Request;
import spark.Response;
import spark.Service;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;

public final class AttendanceApi {
    private static final String JSON = "application/json";
    private final int port;
    private final RegisterClockEventUseCase registerClockEvent;
    private final AssignScheduleUseCase assignSchedule;
    private final AddJustificationUseCase addJustification;
    private final EvaluateDayUseCase evaluateDay;
    private final EvaluatePeriodUseCase evaluatePeriod;
    private final ListClockEventsUseCase listClockEvents;
    private final ListEmployeeSchedulesUseCase listEmployeeSchedules;
    private final ListJustificationsUseCase listJustifications;
    private final ClockEventDeserializer clockEventDeserializer;
    private final ClockEventSerializer clockEventSerializer;
    private final ScheduleSerializer scheduleSerializer;
    private final DailyEvaluationSerializer evaluationSerializer;
    private final JustificationSerializer justificationSerializer;
    private final HttpStatusMapper statusMapper;

    public AttendanceApi(int port, RegisterClockEventUseCase registerClockEvent, AssignScheduleUseCase assignSchedule,
                         AddJustificationUseCase addJustification, EvaluateDayUseCase evaluateDay,
                         EvaluatePeriodUseCase evaluatePeriod, ListClockEventsUseCase listClockEvents,
                         ListEmployeeSchedulesUseCase listEmployeeSchedules, ListJustificationsUseCase listJustifications,
                         ClockEventDeserializer clockEventDeserializer, ClockEventSerializer clockEventSerializer,
                         ScheduleSerializer scheduleSerializer, DailyEvaluationSerializer evaluationSerializer,
                         JustificationSerializer justificationSerializer,
                         HttpStatusMapper statusMapper) {
        this.port = port;
        this.registerClockEvent = registerClockEvent;
        this.assignSchedule = assignSchedule;
        this.addJustification = addJustification;
        this.evaluateDay = evaluateDay;
        this.evaluatePeriod = evaluatePeriod;
        this.listClockEvents = listClockEvents;
        this.listEmployeeSchedules = listEmployeeSchedules;
        this.listJustifications = listJustifications;
        this.clockEventDeserializer = clockEventDeserializer;
        this.clockEventSerializer = clockEventSerializer;
        this.scheduleSerializer = scheduleSerializer;
        this.evaluationSerializer = evaluationSerializer;
        this.justificationSerializer = justificationSerializer;
        this.statusMapper = statusMapper;
    }

    public void start() {
        Service http = Service.ignite().port(port);
        enableCors(http);
        http.post("/clock-events", this::postClockEvent);
        http.get("/employees/:employee/clock-events", this::getClockEvents);
        http.get("/employees/:employee/schedules", this::getSchedules);
        http.post("/employees/:employee/schedules", this::postSchedule);
        http.get("/employees/:employee/justifications", this::getJustifications);
        http.post("/employees/:employee/justifications", this::postJustification);
        http.get("/employees/:employee/evaluations/:date", this::getEvaluation);
        http.get("/employees/:employee/evaluations", this::getEvaluations);
        http.exception(DomainException.class, (exception, request, response) ->
                reject(response, statusMapper.statusOf(exception.code()), exception.code().name(), exception.getMessage()));
        http.exception(IllegalArgumentException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
        http.exception(JsonParseException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
        http.exception(DateTimeException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
    }

    private String postClockEvent(Request request, Response response) {
        registerClockEvent.execute(clockEventDeserializer.deserialize(request.body()));
        return created(response);
    }

    private String getClockEvents(Request request, Response response) {
        LocalDate date = LocalDate.parse(requiredQuery(request, "date"));
        response.type(JSON);
        return clockEventSerializer.serialize(listClockEvents.execute(employeeOf(request), date));
    }

    private String getSchedules(Request request, Response response) {
        response.type(JSON);
        return scheduleSerializer.serialize(listEmployeeSchedules.execute(employeeOf(request)));
    }

    private String postSchedule(Request request, Response response) {
        JsonObject body = bodyOf(request);
        assignSchedule.execute(new EmployeeSchedule(
                employeeOf(request),
                scheduleSerializer.deserialize(requiredField(body, "schedule").toString()),
                new DateRange(LocalDate.parse(requiredText(body, "start")),
                        LocalDate.parse(requiredText(body, "end")))));
        return created(response);
    }

    private String getJustifications(Request request, Response response) {
        response.type(JSON);
        return justificationSerializer.serialize(listJustifications.execute(employeeOf(request)));
    }

    private String postJustification(Request request, Response response) {
        JsonObject body = bodyOf(request);
        addJustification.execute(new Justification(
                employeeOf(request),
                LocalDate.parse(requiredText(body, "date")),
                requiredText(body, "reason")));
        return created(response);
    }

    private String getEvaluation(Request request, Response response) {
        DailyEvaluation evaluation = evaluateDay.execute(employeeOf(request), LocalDate.parse(request.params(":date")));
        response.type(JSON);
        return evaluationSerializer.serialize(evaluation);
    }

    private String getEvaluations(Request request, Response response) {
        DateRange period = new DateRange(
                LocalDate.parse(requiredQuery(request, "from")),
                LocalDate.parse(requiredQuery(request, "to")));
        List<DailyEvaluation> evaluations = evaluatePeriod.execute(employeeOf(request), period);
        response.type(JSON);
        return evaluationSerializer.serialize(evaluations);
    }

    private static EmployeeId employeeOf(Request request) {
        return new EmployeeId(request.params(":employee"));
    }

    private static JsonObject bodyOf(Request request) {
        JsonElement body = JsonParser.parseString(request.body());
        if (!body.isJsonObject()) throw new DomainException(ErrorCode.IncompleteData, "Request body must be a JSON object");
        return body.getAsJsonObject();
    }

    private static JsonElement requiredField(JsonObject body, String name) {
        JsonElement value = body.get(name);
        if (value == null || value.isJsonNull())
            throw new DomainException(ErrorCode.IncompleteData, "Request is missing field " + name);
        return value;
    }

    private static String requiredText(JsonObject body, String name) {
        JsonElement value = requiredField(body, name);
        if (!value.isJsonPrimitive())
            throw new DomainException(ErrorCode.IncompleteData, "Request field " + name + " must be a text");
        return value.getAsString();
    }

    private static String requiredQuery(Request request, String name) {
        String value = request.queryParams(name);
        if (value == null || value.isBlank())
            throw new DomainException(ErrorCode.IncompleteData, "Request is missing query parameter " + name);
        return value;
    }

    private static String created(Response response) {
        response.status(201);
        response.type(JSON);
        return "{\"status\":\"created\"}";
    }

    private static void enableCors(Service http) {
        http.before((request, response) -> response.header("Access-Control-Allow-Origin", "*"));
        http.options("/*", (request, response) -> {
            response.header("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            response.header("Access-Control-Allow-Headers", "Content-Type");
            return "";
        });
    }

    private static void reject(Response response, int status, String error, String message) {
        JsonObject body = new JsonObject();
        body.addProperty("error", error);
        body.addProperty("message", message);
        response.status(status);
        response.type(JSON);
        response.body(body.toString());
    }
}