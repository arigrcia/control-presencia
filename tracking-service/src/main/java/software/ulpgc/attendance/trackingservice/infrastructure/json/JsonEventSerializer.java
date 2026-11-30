package software.ulpgc.attendance.trackingservice.infrastructure.json;

import com.google.gson.Gson;
import software.ulpgc.attendance.trackingservice.architecture.model.Event;

public final class JsonEventSerializer {
    private static final Gson GSON = new Gson();

    public String serialize(Event event) {
        return GSON.toJson(event);
    }
}