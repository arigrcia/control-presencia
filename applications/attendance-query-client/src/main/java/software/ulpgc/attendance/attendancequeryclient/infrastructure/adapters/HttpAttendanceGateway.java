package software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.Incident;
import software.ulpgc.attendance.attendancequeryclient.architecture.ports.AttendanceGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters.HttpConnection.encode;

public record HttpAttendanceGateway(String url) implements AttendanceGateway {

    @Override
    public List<DailyEvaluation> evaluations(String employee, LocalDate from, LocalDate to) {
        String body = connection().get("/employees/" + encode(employee) + "/evaluations?from=" + from + "&to=" + to);
        return objectsOf(JsonParser.parseString(body).getAsJsonArray()).stream()
                .map(HttpAttendanceGateway::evaluationOf)
                .toList();
    }

    @Override
    public List<ClockEvent> clockEvents(String employee, LocalDate date) {
        String body = connection().get("/employees/" + encode(employee) + "/clock-events?date=" + date);
        return objectsOf(JsonParser.parseString(body).getAsJsonArray()).stream()
                .map(HttpAttendanceGateway::clockEventOf)
                .toList();
    }

    private static List<JsonObject> objectsOf(JsonArray array) {
        return array.asList().stream().map(JsonElement::getAsJsonObject).toList();
    }

    private static DailyEvaluation evaluationOf(JsonObject object) {
        return new DailyEvaluation(
                object.get("employee").getAsString(),
                LocalDate.parse(object.get("date").getAsString()),
                DailyEvaluation.Status.valueOf(object.get("status").getAsString()),
                object.get("expectedMinutes").getAsInt(),
                object.get("workedMinutes").getAsInt(),
                objectsOf(object.getAsJsonArray("incidents")).stream().map(HttpAttendanceGateway::incidentOf).toList());
    }

    private static Incident incidentOf(JsonObject object) {
        return new Incident(
                Incident.Type.valueOf(object.get("type").getAsString()),
                LocalDateTime.parse(object.get("time").getAsString()),
                object.get("justified").getAsBoolean());
    }

    private static ClockEvent clockEventOf(JsonObject object) {
        return new ClockEvent(
                object.get("employee").getAsString(),
                object.get("building").getAsString(),
                LocalDateTime.parse(object.get("time").getAsString()),
                ClockEvent.Type.valueOf(object.get("type").getAsString()));
    }

    private HttpConnection connection() {
        return new HttpConnection(url);
    }
}