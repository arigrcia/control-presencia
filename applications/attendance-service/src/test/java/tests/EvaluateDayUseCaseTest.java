package tests;

import org.junit.jupiter.api.BeforeEach;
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
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;
import software.ulpgc.attendance.attendanceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluateDayUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryEmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.memory.MemoryJustificationRepository;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EvaluateDayUseCaseTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private static final ContinuousSchedule OFFICE = new ContinuousSchedule(
            new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
    private static final DateRange DECEMBER = new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
    private final MemoryEmployeeRepository employees = new MemoryEmployeeRepository();
    private final MemoryEmployeeScheduleRepository employeeSchedules = new MemoryEmployeeScheduleRepository();
    private final MemoryClockEventRepository clockEvents = new MemoryClockEventRepository();
    private final MemoryJustificationRepository justifications = new MemoryJustificationRepository();
    private final EvaluateDayUseCase useCase = new EvaluateDayUseCase(employees, employeeSchedules,
            clockEvents, justifications, new AttendanceEvaluator(Duration.ofMinutes(5)));

    @BeforeEach
    void saveEmployee() {
        employees.save(new Employee(EMPLOYEE, "Test Employee"));
    }

    private void assignOffice() {
        employeeSchedules.save(new EmployeeSchedule(EMPLOYEE, OFFICE, DECEMBER));
    }

    @Test
    @DisplayName("Evaluates a punctual day of an assigned schedule")
    void evaluates_punctual_day() {
        assignOffice();
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(8, 0), ClockEvent.Type.In));
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(15, 0), ClockEvent.Type.Out));

        DailyEvaluation evaluation = useCase.execute(EMPLOYEE, MONDAY);

        assertThat(evaluation.status()).isEqualTo(DayStatus.Present);
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Rejects the evaluation of an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> useCase.execute(new EmployeeId("E999"), MONDAY))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }

    @Test
    @DisplayName("Rejects the evaluation of an employee without schedule")
    void rejects_employee_without_schedule() {
        assertThatThrownBy(() -> useCase.execute(EMPLOYEE, MONDAY))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.ScheduleNotAssigned);
    }

    @Test
    @DisplayName("Rejects a date outside the assigned period")
    void rejects_date_outside_period() {
        assignOffice();

        assertThatThrownBy(() -> useCase.execute(EMPLOYEE, LocalDate.of(2027, 1, 4)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DateOutOfRange);
    }

    @Test
    @DisplayName("Marks the absence of a justified day as justified")
    void marks_justified_absence() {
        assignOffice();
        justifications.save(new Justification(EMPLOYEE, MONDAY, "Medical appointment"));

        DailyEvaluation evaluation = useCase.execute(EMPLOYEE, MONDAY);

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.Absence, MONDAY.atTime(8, 0), true));
    }

    @Test
    @DisplayName("Uses the last assigned schedule when several cover the same day")
    void uses_last_assigned_schedule() {
        assignOffice();
        ContinuousSchedule morning = new ContinuousSchedule(
                new TimeSlot(LocalTime.of(9, 0), LocalTime.of(13, 0)), EnumSet.of(DayOfWeek.MONDAY));
        employeeSchedules.save(new EmployeeSchedule(EMPLOYEE, morning, DECEMBER));

        assertThat(useCase.execute(EMPLOYEE, MONDAY).expectedTime()).isEqualTo(Duration.ofHours(4));
    }

    private void assignNightDuty() {
        OnCallSchedule duty = new OnCallSchedule(LocalTime.of(20, 0), Duration.ofHours(12), Set.of(MONDAY));
        employeeSchedules.save(new EmployeeSchedule(EMPLOYEE, duty, DECEMBER));
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.atTime(20, 0), ClockEvent.Type.In));
        clockEvents.save(new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", MONDAY.plusDays(1).atTime(8, 0), ClockEvent.Type.Out));
    }

    @Test
    @DisplayName("Evaluates a duty that ends on the next day")
    void evaluates_duty_ending_next_day() {
        assignNightDuty();

        DailyEvaluation evaluation = useCase.execute(EMPLOYEE, MONDAY);

        assertThat(evaluation.workedTime()).isEqualTo(Duration.ofHours(12));
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Ignores the clock out of a duty that started on the previous day")
    void ignores_clock_out_of_previous_duty() {
        assignNightDuty();

        DailyEvaluation evaluation = useCase.execute(EMPLOYEE, MONDAY.plusDays(1));

        assertThat(evaluation.status()).isEqualTo(DayStatus.DayOff);
        assertThat(evaluation.hasIncidents()).isFalse();
    }
}