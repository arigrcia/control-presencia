package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EmployeeSerializerTest {
    private static final Employee OFFICE_EMPLOYEE = new Employee(new EmployeeId("E001"), "Office Test Employee");
    private final EmployeeSerializer serializer = new EmployeeSerializer();

    @Test
    @DisplayName("Reads back the same employee it writes")
    void reads_back_the_same_employee() {
        String json = serializer.serialize(OFFICE_EMPLOYEE);

        assertThat(serializer.deserialize(json)).isEqualTo(OFFICE_EMPLOYEE);
    }

    @Test
    @DisplayName("Rejects an employee without name as incomplete data")
    void rejects_employee_without_name() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"E001\"}"))
                .isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code())
                .isEqualTo(ErrorCode.IncompleteData);
    }

    @Test
    @DisplayName("Rejects an employee with a blank name")
    void rejects_employee_with_blank_name() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"E001\",\"name\":\"\"}"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Rejects an employee whose name is not a text")
    void rejects_employee_whose_name_is_not_a_text() {
        assertThatThrownBy(() -> serializer.deserialize("{\"id\":\"E001\",\"name\":{}}"))
                .isInstanceOf(DomainException.class)
                .extracting(e -> ((DomainException) e).code())
                .isEqualTo(ErrorCode.IncompleteData);
    }
}