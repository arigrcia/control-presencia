package software.ulpgc.attendance.employeeservice.infrastructure.adapters.spark;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.architecture.usecases.GetEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.ListEmployeesUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.RegisterEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;
import spark.Request;
import spark.Response;
import spark.Service;

public final class EmployeeApi {
    private static final String JSON = "application/json";
    private final int port;
    private final RegisterEmployeeUseCase registerEmployee;
    private final GetEmployeeUseCase getEmployee;
    private final ListEmployeesUseCase listEmployees;
    private final EmployeeSerializer serializer;
    private final HttpStatusMapper statusMapper;

    public EmployeeApi(int port, RegisterEmployeeUseCase registerEmployee, GetEmployeeUseCase getEmployee,
                       ListEmployeesUseCase listEmployees, EmployeeSerializer serializer, HttpStatusMapper statusMapper) {
        this.port = port;
        this.registerEmployee = registerEmployee;
        this.getEmployee = getEmployee;
        this.listEmployees = listEmployees;
        this.serializer = serializer;
        this.statusMapper = statusMapper;
    }

    public void start() {
        Service http = Service.ignite().port(port);
        enableCors(http);
        http.get("/employees", this::getEmployees);
        http.get("/employees/:employee", this::getEmployee);
        http.post("/employees", this::postEmployee);
        http.exception(DomainException.class, (exception, request, response) ->
                reject(response, statusMapper.statusOf(exception.code()), exception.code().name(), exception.getMessage()));
        http.exception(IllegalArgumentException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
        http.exception(JsonParseException.class, (exception, request, response) ->
                reject(response, 400, "InvalidRequest", exception.getMessage()));
    }

    private String getEmployees(Request request, Response response) {
        response.type(JSON);
        return serializer.serialize(listEmployees.execute());
    }

    private String getEmployee(Request request, Response response) {
        response.type(JSON);
        return serializer.serialize(getEmployee.execute(new EmployeeId(request.params(":employee"))));
    }

    private String postEmployee(Request request, Response response) {
        registerEmployee.execute(serializer.deserialize(request.body()));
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