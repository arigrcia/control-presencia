package software.ulpgc.attendance.attendanceservice.architecture.ports.processing;

import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;

public interface EmployeeDeserializer {
    Employee deserialize(String json);
}