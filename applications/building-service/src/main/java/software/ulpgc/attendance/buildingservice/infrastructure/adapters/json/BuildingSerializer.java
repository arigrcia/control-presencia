package software.ulpgc.attendance.buildingservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;

import java.util.List;

public final class BuildingSerializer {

    public String serialize(Building building) {
        return toJson(building).toString();
    }

    public String serialize(List<Building> buildings) {
        JsonArray array = new JsonArray();
        buildings.forEach(building -> array.add(toJson(building)));
        return array.toString();
    }

    public Building deserialize(String json) {
        JsonElement element = JsonParser.parseString(json);
        if (!element.isJsonObject()) throw new DomainException(ErrorCode.IncompleteData, "Building must be a JSON object");
        JsonObject object = element.getAsJsonObject();
        return new Building(new BuildingId(field(object, "id")), field(object, "name"));
    }

    private static JsonObject toJson(Building building) {
        JsonObject object = new JsonObject();
        object.addProperty("id", building.id().value());
        object.addProperty("name", building.name());
        return object;
    }

    private static String field(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonPrimitive())
            throw new DomainException(ErrorCode.IncompleteData, "Building is missing field " + name);
        return value.getAsString();
    }
}