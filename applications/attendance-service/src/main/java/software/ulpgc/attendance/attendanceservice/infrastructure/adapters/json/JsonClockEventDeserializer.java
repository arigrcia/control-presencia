package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.ClockEventDeserializer;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public final class JsonClockEventDeserializer implements ClockEventDeserializer {
    private final ZoneId zone;

    public JsonClockEventDeserializer(ZoneId zone) {
        this.zone = zone;
    }

    @Override
    public ClockEvent deserialize(String json) {
        JsonElement element = JsonParser.parseString(json);
        if (!element.isJsonObject()) throw new DomainException(ErrorCode.IncompleteData, "Clock event must be a JSON object");
        JsonObject object = element.getAsJsonObject();
        return new ClockEvent(
                new EmployeeId(field(object, "employee")),
                field(object, "building"),
                field(object, "ss"),
                LocalDateTime.ofInstant(Instant.parse(field(object, "ts")), zone),
                ClockEvent.Type.valueOf(field(object, "type")));
    }

    private static String field(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonPrimitive())
            throw new DomainException(ErrorCode.IncompleteData, "Clock event is missing field " + name);
        return value.getAsString();
    }
}