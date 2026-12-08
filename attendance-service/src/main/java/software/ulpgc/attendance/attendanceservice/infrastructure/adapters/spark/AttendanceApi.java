package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.ClockEventDeserializer;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluateDayUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.RegisterClockEventUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.DailyEvaluationSerializer;
import spark.Request;
import spark.Response;
import spark.Service;

import java.time.DateTimeException;
import java.time.LocalDate;

public final class AttendanceApi {
    private static final String JSON = "application/json";
    private final int port;
    private final RegisterClockEventUseCase registerClockEvent;
    private final EvaluateDayUseCase evaluateDay;
    private final ClockEventDeserializer clockEventDeserializer;
    private final DailyEvaluationSerializer evaluationSerializer;
    private final HttpStatusMapper statusMapper;

    public AttendanceApi(int port, RegisterClockEventUseCase registerClockEvent, EvaluateDayUseCase evaluateDay,
                         ClockEventDeserializer clockEventDeserializer, DailyEvaluationSerializer evaluationSerializer,
                         HttpStatusMapper statusMapper) {
        this.port = port;
        this.registerClockEvent = registerClockEvent;
        this.evaluateDay = evaluateDay;
        this.clockEventDeserializer = clockEventDeserializer;
        this.evaluationSerializer = evaluationSerializer;
        this.statusMapper = statusMapper;
    }

    public void start() {
        Service http = Service.ignite().port(port);
        http.post("/clock-events", this::postClockEvent);
        http.get("/employees/:employee/evaluations/:date", this::getEvaluation);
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
        response.status(201);
        response.type(JSON);
        return "{\"status\":\"registered\"}";
    }

    private String getEvaluation(Request request, Response response) {
        DailyEvaluation evaluation = evaluateDay.execute(
                new EmployeeId(request.params(":employee")), LocalDate.parse(request.params(":date")));
        response.type(JSON);
        return evaluationSerializer.serialize(evaluation);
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