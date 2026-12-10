package software.ulpgc.attendance.clockinclient.infrastructure.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.architecture.ports.AttendanceGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static software.ulpgc.attendance.clockinclient.infrastructure.adapters.HttpConnection.encode;

public record HttpAttendanceGateway(String url) implements AttendanceGateway {
    private static final String SOURCE_SYSTEM = "clock-in-client";

    @Override
    public void register(ClockEvent event) {
        connection().post("/clock-events", toJson(event).toString());
    }

    @Override
    public List<ClockEvent> clockEvents(String employee, LocalDate date) {
        String body = connection().get("/employees/" + encode(employee) + "/clock-events?date=" + date);
        return JsonParser.parseString(body).getAsJsonArray().asList().stream()
                .map(JsonElement::getAsJsonObject)
                .map(HttpAttendanceGateway::clockEventOf)
                .toList();
    }

    private static JsonObject toJson(ClockEvent event) {
        JsonObject object = new JsonObject();
        object.addProperty("ts", event.time().atZone(ZoneId.systemDefault()).toInstant().toString());
        object.addProperty("ss", SOURCE_SYSTEM);
        object.addProperty("employee", event.employee());
        object.addProperty("building", event.building());
        object.addProperty("type", event.type().name());
        return object;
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