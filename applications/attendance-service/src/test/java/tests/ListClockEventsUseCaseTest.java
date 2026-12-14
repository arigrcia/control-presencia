package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListClockEventsUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ListClockEventsUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryClockEventRepository clockEvents = new MemoryClockEventRepository();
    private final ListClockEventsUseCase useCase = new ListClockEventsUseCase(employees, clockEvents);

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    @Test
    @DisplayName("Lists the clock events of an employee on a day")
    void lists_clock_events_of_a_day() {
        ClockEvent in = new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(8, 0), ClockEvent.Type.In);
        ClockEvent out = new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(15, 0), ClockEvent.Type.Out);
        clockEvents.save(out);
        clockEvents.save(in);
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", LocalDateTime.of(2026, 12, 8, 8, 0), ClockEvent.Type.In));

        assertThat(useCase.execute(EMPLOYEE, MONDAY)).containsExactly(in, out);
    }

    @Test
    @DisplayName("Rejects listing clock events of an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new EmployeeId("E999"), MONDAY))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }
}