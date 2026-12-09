package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListenEmployeeEventsUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonEmployeeDeserializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

public class ListenEmployeeEventsUseCaseTest {

    @Test
    @DisplayName("Saves the employees received from employee-service")
    void saves_received_employees() {
        List<Consumer<String>> listeners = new ArrayList<>();
        MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
        new ListenEmployeeEventsUseCase(listeners::add, new JsonEmployeeDeserializer(), employees).execute();

        listeners.getFirst().accept("{\"id\":\"E005\",\"name\":\"Warehouse Test Employee\",\"ts\":\"2026-12-09T10:00:00Z\",\"ss\":\"employee-service\"}");

        assertThat(employees.getById(new EmployeeId("E005")))
                .contains(new Employee(new EmployeeId("E005"), "Warehouse Test Employee"));
    }
}