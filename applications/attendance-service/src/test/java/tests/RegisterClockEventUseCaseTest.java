package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ClockEventPolicy;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.RegisterClockEventUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RegisterClockEventUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryClockEventRepository clockEvents = new MemoryClockEventRepository();
    private final RegisterClockEventUseCase useCase =
            new RegisterClockEventUseCase(employees, clockEvents, new ClockEventPolicy());

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    private static ClockEvent event(EmployeeId employee, LocalDateTime time, ClockEvent.Type type) {
        return new ClockEvent(employee, "B01", "qr-reader-01", time, type);
    }

    @Test
    @DisplayName("Registers a valid clock in")
    void registers_valid_clock_in() {
        useCase.execute(event(EMPLOYEE, MONDAY.atTime(8, 0), ClockEvent.Type.In));

        assertThat(clockEvents.getByEmployeeAndDate(EMPLOYEE, MONDAY)).hasSize(1);
    }

    @Test
    @DisplayName("Rejects a clock event of an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(event(new EmployeeId("E999"), MONDAY.atTime(8, 0), ClockEvent.Type.In)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }

    @Test
    @DisplayName("Rejects a duplicate clock in without saving it")
    void rejects_duplicate_clock_in() {
        useCase.execute(event(EMPLOYEE, MONDAY.atTime(8, 0), ClockEvent.Type.In));

        assertThatThrownBy(() -> useCase.execute(event(EMPLOYEE, MONDAY.atTime(8, 5), ClockEvent.Type.In)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DuplicateClockEvent);
        assertThat(clockEvents.getByEmployeeAndDate(EMPLOYEE, MONDAY)).hasSize(1);
    }

    @Test
    @DisplayName("Accepts the clock out of a night shift on the next day")
    void accepts_night_shift_clock_out_next_day() {
        useCase.execute(event(EMPLOYEE, MONDAY.atTime(22, 0), ClockEvent.Type.In));

        assertThatCode(() -> useCase.execute(event(EMPLOYEE, MONDAY.plusDays(1).atTime(6, 0), ClockEvent.Type.Out)))
                .doesNotThrowAnyException();
    }
}