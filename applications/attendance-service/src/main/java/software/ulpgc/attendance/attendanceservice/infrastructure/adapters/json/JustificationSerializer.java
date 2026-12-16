package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;

import java.util.List;

public final class JustificationSerializer {

    public String serialize(List<Justification> justifications) {
        JsonArray array = new JsonArray();
        justifications.forEach(justification -> array.add(toJson(justification)));
        return array.toString();
    }

    private static JsonObject toJson(Justification justification) {
        JsonObject object = new JsonObject();
        object.addProperty("date", justification.date().toString());
        object.addProperty("reason", justification.reason());
        return object;
    }
}