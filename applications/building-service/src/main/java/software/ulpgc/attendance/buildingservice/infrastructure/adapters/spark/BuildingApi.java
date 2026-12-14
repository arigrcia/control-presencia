package software.ulpgc.attendance.buildingservice.infrastructure.adapters.spark;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.architecture.usecases.GetBuildingUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.ListBuildingsUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.RegisterBuildingUseCase;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.json.BuildingSerializer;
import spark.Request;
import spark.Response;
import spark.Service;

public final class BuildingApi {
    private static final String JSON = "application/json";
    private final int port;
    private final RegisterBuildingUseCase registerBuilding;
    private final GetBuildingUseCase getBuilding;
    private final ListBuildingsUseCase listBuildings;
    private final BuildingSerializer serializer;
    private final HttpStatusMapper statusMapper;

    public BuildingApi(int port, RegisterBuildingUseCase registerBuilding, GetBuildingUseCase getBuilding,
                       ListBuildingsUseCase listBuildings, BuildingSerializer serializer, HttpStatusMapper statusMapper) {
        this.port = port;
        this.registerBuilding = registerBuilding;
        this.getBuilding = getBuilding;
        this.listBuildings = listBuildings;
        this.serializer = serializer;
        this.statusMapper = statusMapper;
    }

    public void start() {
        Service http = Service.ignite().port(port);
        enableCors(http);
        http.get("/buildings", this::getBuildings);
        http.get("/buildings/:building", this::getBuilding);
        http.post("/buildings", this::postBuilding);
        http.exception(DomainException.class, (exception, request, response) ->
                reject(response, statusMapper.statusOf(exception.code()), exception.code().name(), exception.getMessage()));
        http.exception(IllegalArgumentException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
        http.exception(JsonParseException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
    }

    private String getBuildings(Request request, Response response) {
        response.type(JSON);
        return serializer.serialize(listBuildings.execute());
    }

    private String getBuilding(Request request, Response response) {
        response.type(JSON);
        return serializer.serialize(getBuilding.execute(new BuildingId(request.params(":building"))));
    }

    private String postBuilding(Request request, Response response) {
        registerBuilding.execute(serializer.deserialize(request.body()));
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