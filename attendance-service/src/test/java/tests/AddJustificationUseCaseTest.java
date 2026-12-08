package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AddJustificationUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryJustificationRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AddJustificationUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryJustificationRepository justifications = new MemoryJustificationRepository();
    private final AddJustificationUseCase useCase = new AddJustificationUseCase(employees, justifications);

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    @Test
    @DisplayName("Adds a justification of an existing employee")
    void adds_justification_of_existing_employee() {
        Justification justification = new Justification(EMPLOYEE, MONDAY, "Medical appointment");

        useCase.execute(justification);

        assertThat(justifications.getByEmployee(EMPLOYEE)).containsExactly(justification);
    }

    @Test
    @DisplayName("Rejects a justification of an unknown employee")
    void rejects_justification_of_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new Justification(new EmployeeId("E999"), MONDAY, "Medical appointment")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }
}