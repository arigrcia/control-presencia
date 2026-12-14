package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;

import java.util.List;

public final class ClockEventSerializer {

    public String serialize(List<ClockEvent> events) {
        JsonArray array = new JsonArray();
        events.forEach(event -> array.add(toJson(event)));
        return array.toString();
    }

    private static JsonObject toJson(ClockEvent event) {
        JsonObject object = new JsonObject();
        object.addProperty("employee", event.employee().value());
        object.addProperty("building", event.building());
        object.addProperty("source", event.source());
        object.addProperty("time", event.time().toString());
        object.addProperty("type", event.type().name());
        return object;
    }
}