package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeScheduleRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class AssignScheduleUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final ContinuousSchedule OFFICE = new ContinuousSchedule(
            new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
    private static final DateRange DECEMBER = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryEmployeeScheduleRepository employeeSchedules = new MemoryEmployeeScheduleRepository();
    private final AssignScheduleUseCase useCase = new AssignScheduleUseCase(employees, employeeSchedules);

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    @Test
    @DisplayName("Assigns a schedule to an existing employee")
    void assigns_schedule_to_existing_employee() {
        EmployeeSchedule employeeSchedule = new EmployeeSchedule(EMPLOYEE, OFFICE, DECEMBER);

        useCase.execute(employeeSchedule);

        assertThat(employeeSchedules.getByEmployee(EMPLOYEE)).containsExactly(employeeSchedule);
    }

    @Test
    @DisplayName("Rejects a schedule for an unknown employee")
    void rejects_schedule_for_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new EmployeeSchedule(new EmployeeId("E999"), OFFICE, DECEMBER)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }
}