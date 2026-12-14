package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.AttendanceEvaluator;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DayStatus;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Holiday;
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;
import software.ulpgc.attendance.attendanceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.model.SplitSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AttendanceEvaluatorTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private static final ContinuousSchedule OFFICE = new ContinuousSchedule(
            new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
    private final AttendanceEvaluator evaluator = new AttendanceEvaluator(Duration.ofMinutes(5));

    private static ClockEvent event(LocalDate date, int hour, int minute, ClockEvent.Type type) {
        return new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", date.atTime(hour, minute), type);
    }

    private DailyEvaluation evaluateMonday(ClockEvent... events) {
        return evaluator.evaluate(EMPLOYEE, MONDAY, OFFICE, List.of(events));
    }

    @Test
    @DisplayName("Evaluates a punctual day without incidents")
    void evaluates_punctual_day_without_incidents() {
        DailyEvaluation evaluation = evaluateMonday(
                event(MONDAY, 8, 0, ClockEvent.Type.In), event(MONDAY, 15, 0, ClockEvent.Type.Out));

        assertThat(evaluation.status()).isEqualTo(DayStatus.Present);
        assertThat(evaluation.expectedTime()).isEqualTo(Duration.ofHours(7));
        assertThat(evaluation.workedTime()).isEqualTo(Duration.ofHours(7));
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Flags a late arrival")
    void flags_late_arrival() {
        DailyEvaluation evaluation = evaluateMonday(
                event(MONDAY, 8, 30, ClockEvent.Type.In), event(MONDAY, 15, 0, ClockEvent.Type.Out));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.LateArrival, LocalDateTime.of(2026, 12, 7, 8, 30)));
    }

    @Test
    @DisplayName("Flags an early departure")
    void flags_early_departure() {
        DailyEvaluation evaluation = evaluateMonday(
                event(MONDAY, 8, 0, ClockEvent.Type.In), event(MONDAY, 14, 0, ClockEvent.Type.Out));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.EarlyDeparture, LocalDateTime.of(2026, 12, 7, 14, 0)));
    }

    @Test
    @DisplayName("Marks a day off without incidents")
    void marks_day_off_without_incidents() {
        LocalDate sunday = LocalDate.of(2026, 12, 6);

        DailyEvaluation evaluation = evaluator.evaluate(EMPLOYEE, sunday, OFFICE, List.of());

        assertThat(evaluation.status()).isEqualTo(DayStatus.DayOff);
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Does not flag a late arrival within the tolerance")
    void does_not_flag_arrival_within_tolerance() {
        DailyEvaluation evaluation = evaluateMonday(
                event(MONDAY, 8, 3, ClockEvent.Type.In), event(MONDAY, 15, 0, ClockEvent.Type.Out));

        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Flags an absence on a working day without clock events")
    void flags_absence_without_clock_events() {
        DailyEvaluation evaluation = evaluateMonday();

        assertThat(evaluation.status()).isEqualTo(DayStatus.Absent);
        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.Absence, LocalDateTime.of(2026, 12, 7, 8, 0)));
    }

    @Test
    @DisplayName("Flags a missing clock out instead of an absence")
    void flags_missing_clock_out() {
        DailyEvaluation evaluation = evaluateMonday(event(MONDAY, 8, 0, ClockEvent.Type.In));

        assertThat(evaluation.status()).isEqualTo(DayStatus.Present);
        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.MissingClockOut, LocalDateTime.of(2026, 12, 7, 8, 0)));
    }

    @Test
    @DisplayName("Does not flag a break in the middle of the day")
    void does_not_flag_break() {
        DailyEvaluation evaluation = evaluateMonday(
                event(MONDAY, 8, 0, ClockEvent.Type.In), event(MONDAY, 11, 0, ClockEvent.Type.Out),
                event(MONDAY, 11, 30, ClockEvent.Type.In), event(MONDAY, 15, 0, ClockEvent.Type.Out));

        assertThat(evaluation.workedTime()).isEqualTo(Duration.ofMinutes(390));
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Flags a late arrival even without its clock out")
    void flags_late_arrival_without_clock_out() {
        DailyEvaluation evaluation = evaluateMonday(event(MONDAY, 9, 0, ClockEvent.Type.In));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.LateArrival, LocalDateTime.of(2026, 12, 7, 9, 0)),
                new Incident(IncidentType.MissingClockOut, LocalDateTime.of(2026, 12, 7, 9, 0)));
    }

    @Test
    @DisplayName("Flags the afternoon absence of a split day")
    void flags_afternoon_absence_of_split_day() {
        SplitSchedule restaurant = new SplitSchedule(
                new TimeSlot(LocalTime.of(10, 0), LocalTime.of(14, 0)),
                new TimeSlot(LocalTime.of(19, 0), LocalTime.of(23, 0)),
                EnumSet.allOf(DayOfWeek.class));

        DailyEvaluation evaluation = evaluator.evaluate(EMPLOYEE, MONDAY, restaurant, List.of(
                event(MONDAY, 10, 0, ClockEvent.Type.In), event(MONDAY, 14, 0, ClockEvent.Type.Out)));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.Absence, LocalDateTime.of(2026, 12, 7, 19, 0)));
    }

    @Test
    @DisplayName("Marks a holiday without expected time or incidents")
    void marks_holiday_without_incidents() {
        LocalDate holiday = LocalDate.of(2026, 12, 8);
        AttendanceEvaluator evaluator = new AttendanceEvaluator(Duration.ofMinutes(5),
                List.of(new Holiday(holiday, "Immaculate Conception")));

        DailyEvaluation evaluation = evaluator.evaluate(EMPLOYEE, holiday, OFFICE, List.of());

        assertThat(evaluation.status()).isEqualTo(DayStatus.Holiday);
        assertThat(evaluation.expectedTime()).isEqualTo(Duration.ZERO);
        assertThat(evaluation.hasIncidents()).isFalse();
    }

    @Test
    @DisplayName("Marks the incidents of a justified day as justified")
    void marks_incidents_of_justified_day() {
        Justification justification = new Justification(EMPLOYEE, MONDAY, "Medical appointment");

        DailyEvaluation evaluation = evaluator.evaluate(EMPLOYEE, MONDAY, OFFICE, List.of(
                        event(MONDAY, 10, 0, ClockEvent.Type.In), event(MONDAY, 15, 0, ClockEvent.Type.Out)),
                List.of(justification));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.LateArrival, LocalDateTime.of(2026, 12, 7, 10, 0), true));
    }

    @Test
    @DisplayName("Ignores a justification of another employee")
    void ignores_justification_of_another_employee() {
        Justification justification = new Justification(new EmployeeId("E002"), MONDAY, "Medical appointment");

        DailyEvaluation evaluation = evaluator.evaluate(EMPLOYEE, MONDAY, OFFICE, List.of(),
                List.of(justification));

        assertThat(evaluation.incidents()).containsExactly(
                new Incident(IncidentType.Absence, LocalDateTime.of(2026, 12, 7, 8, 0)));
    }
}