package software.ulpgc.attendance.employeeservice.infrastructure.adapters.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;

import java.util.List;

public final class EmployeeSerializer {

    public String serialize(Employee employee) {
        return toJson(employee).toString();
    }

    public String serialize(List<Employee> employees) {
        JsonArray array = new JsonArray();
        employees.forEach(employee -> array.add(toJson(employee)));
        return array.toString();
    }

    public Employee deserialize(String json) {
        JsonElement element = JsonParser.parseString(json);
        if (!element.isJsonObject()) throw new DomainException(ErrorCode.IncompleteData, "Employee must be a JSON object");
        JsonObject object = element.getAsJsonObject();
        return new Employee(new EmployeeId(field(object, "id")), field(object, "name"));
    }

    public JsonObject toJson(Employee employee) {
        JsonObject object = new JsonObject();
        object.addProperty("id", employee.id().value());
        object.addProperty("name", employee.name());
        return object;
    }

    private static String field(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || !value.isJsonPrimitive())
            throw new DomainException(ErrorCode.IncompleteData, "Employee is missing field " + name);
        return value.getAsString();
    }
}