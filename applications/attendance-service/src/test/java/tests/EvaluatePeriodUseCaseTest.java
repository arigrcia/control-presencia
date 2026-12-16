package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.AttendanceEvaluator;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.DayStatus;
import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.Holiday;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluateDayUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluatePeriodUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryJustificationRepository;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EvaluatePeriodUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);

    @Test
    @DisplayName("Evaluates every day of a period")
    void evaluates_every_day_of_period() {
        MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
        MemoryEmployeeScheduleRepository employeeSchedules = new MemoryEmployeeScheduleRepository();
        MemoryClockEventRepository clockEvents = new MemoryClockEventRepository();
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
        employeeSchedules.save(new EmployeeSchedule(EMPLOYEE,
                new ContinuousSchedule(new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)),
                new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))));
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(8, 0), ClockEvent.Type.In));
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(15, 0), ClockEvent.Type.Out));
        EvaluateDayUseCase evaluateDay = new EvaluateDayUseCase(employees, employeeSchedules, clockEvents,
                new MemoryJustificationRepository(),
                new AttendanceEvaluator(Duration.ofMinutes(5), List.of(new Holiday(LocalDate.of(2026, 12, 8), "Immaculate Conception"))));
        EvaluatePeriodUseCase useCase = new EvaluatePeriodUseCase(evaluateDay);

        List<DailyEvaluation> evaluations = useCase.execute(EMPLOYEE, new DateRange(LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 9)));

        assertThat(evaluations).extracting(DailyEvaluation::status)
                .containsExactly(DayStatus.DayOff, DayStatus.Present, DayStatus.Holiday, DayStatus.Absent);
    }

    @Test
    @DisplayName("Rejects a period longer than a year")
    void rejects_period_longer_than_a_year() {
        EvaluateDayUseCase evaluateDay = new EvaluateDayUseCase(new MemoryEmployeeRepository(), new MemoryEmployeeScheduleRepository(),
                new MemoryClockEventRepository(), new MemoryJustificationRepository(), new AttendanceEvaluator(Duration.ofMinutes(5)));
        EvaluatePeriodUseCase useCase = new EvaluatePeriodUseCase(evaluateDay);

        assertThatThrownBy(() -> useCase.execute(EMPLOYEE, new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 2))))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DateOutOfRange);
    }
}