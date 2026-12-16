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
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListEmployeeSchedulesUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeScheduleRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ListEmployeeSchedulesUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final DateRange DECEMBER = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryEmployeeScheduleRepository employeeSchedules = new MemoryEmployeeScheduleRepository();
    private final ListEmployeeSchedulesUseCase useCase = new ListEmployeeSchedulesUseCase(employees, employeeSchedules);

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    @Test
    @DisplayName("Lists the schedules of an employee in the order they were assigned")
    void lists_schedules_in_assignment_order() {
        EmployeeSchedule first = scheduleFrom(EMPLOYEE, 8);
        EmployeeSchedule second = scheduleFrom(EMPLOYEE, 9);
        employeeSchedules.save(first);
        employeeSchedules.save(scheduleFrom(new EmployeeId("E002"), 10));
        employeeSchedules.save(second);

        assertThat(useCase.execute(EMPLOYEE)).containsExactly(first, second);
    }

    @Test
    @DisplayName("Returns no schedules for an employee without assignments")
    void returns_no_schedules() {
        assertThat(useCase.execute(EMPLOYEE)).isEmpty();
    }

    @Test
    @DisplayName("Rejects listing schedules of an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new EmployeeId("E999")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }

    private static EmployeeSchedule scheduleFrom(EmployeeId employee, int hour) {
        return new EmployeeSchedule(employee,
                new ContinuousSchedule(new TimeSlot(LocalTime.of(hour, 0), LocalTime.of(15, 0)), Set.of(DayOfWeek.MONDAY)),
                DECEMBER);
    }
}