package software.ulpgc.attendance.trackingservice.infrastructure.adapters.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import software.ulpgc.attendance.trackingservice.architecture.model.Event;

import java.time.Instant;

public final class JsonEventSerializer {
    private static final JsonSerializer<Instant> INSTANT_AS_TEXT = (instant, type, context) -> new JsonPrimitive(instant.toString());
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Instant.class, INSTANT_AS_TEXT)
            .create();

    public String serialize(Event event) {
        return GSON.toJson(event);
    }
}