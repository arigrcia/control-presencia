package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.processing.EmployeeDeserializer;

public final class JsonEmployeeDeserializer implements EmployeeDeserializer {

    @Override
    public Employee deserialize(String json) {
        JsonObject object = JsonParser.parseString(json).getAsJsonObject();
        return new Employee(new EmployeeId(field(object, "id")), field(object, "name"));
    }

    private static String field(JsonObject object, String name) {
        JsonElement value = object.get(name);
        if (value == null || value.isJsonNull())
            throw new DomainException(ErrorCode.IncompleteData, "Employee event is missing field " + name);
        return value.getAsString();
    }
}