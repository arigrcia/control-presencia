package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonEmployeeDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JsonEmployeeDeserializerTest {
    private final JsonEmployeeDeserializer deserializer = new JsonEmployeeDeserializer();

    @Test
    @DisplayName("Deserializes an employee event published by employee-service")
    void deserializes_employee_event() {
        Employee employee = deserializer.deserialize(
                "{\"id\":\"E005\",\"name\":\"Warehouse Test Employee\",\"ts\":\"2026-12-09T10:00:00Z\",\"ss\":\"employee-service\"}");

        assertThat(employee).isEqualTo(new Employee(new EmployeeId("E005"), "Warehouse Test Employee"));
    }

    @Test
    @DisplayName("Rejects an employee event without id as incomplete data")
    void rejects_employee_event_without_id() {
        assertThatThrownBy(() -> deserializer.deserialize("{\"name\":\"Warehouse Test Employee\"}"))
                .isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code())
                .isEqualTo(ErrorCode.IncompleteData);
    }
}