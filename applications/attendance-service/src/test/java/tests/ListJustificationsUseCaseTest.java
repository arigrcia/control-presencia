package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListJustificationsUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryJustificationRepository;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ListJustificationsUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryJustificationRepository justifications = new MemoryJustificationRepository();
    private final ListJustificationsUseCase useCase = new ListJustificationsUseCase(employees, justifications);

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    @Test
    @DisplayName("Lists only the justifications of the employee")
    void lists_justifications_of_employee() {
        Justification medical = new Justification(EMPLOYEE, LocalDate.of(2026, 12, 9), "Medical appointment");
        justifications.save(medical);
        justifications.save(new Justification(new EmployeeId("E002"), LocalDate.of(2026, 12, 9), "Training"));

        assertThat(useCase.execute(EMPLOYEE)).containsExactly(medical);
    }

    @Test
    @DisplayName("Rejects listing justifications of an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new EmployeeId("E999")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }
}