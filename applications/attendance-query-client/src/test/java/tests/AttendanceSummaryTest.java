package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.AttendanceSummary;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.Incident;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AttendanceSummaryTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);

    @Test
    @DisplayName("An empty period has an empty summary")
    void empty_period_has_empty_summary() {
        assertThat(AttendanceSummary.of(List.of())).isEqualTo(new AttendanceSummary(0, 0, 0, 0, 0));
    }

    @Test
    @DisplayName("Counts present and absent days, worked minutes and incidents of a period")
    void summarizes_a_period() {
        List<DailyEvaluation> evaluations = List.of(
                new DailyEvaluation("E001", MONDAY, DailyEvaluation.Status.Present, 420, 408,
                        List.of(new Incident(Incident.Type.LateArrival, MONDAY.atTime(8, 12), false))),
                new DailyEvaluation("E001", MONDAY.plusDays(1), DailyEvaluation.Status.Absent, 420, 0,
                        List.of(new Incident(Incident.Type.Absence, MONDAY.plusDays(1).atTime(8, 0), true))),
                new DailyEvaluation("E001", MONDAY.plusDays(5), DailyEvaluation.Status.DayOff, 0, 0, List.of()));

        assertThat(AttendanceSummary.of(evaluations)).isEqualTo(new AttendanceSummary(3, 1, 1, 408, 2));
    }
}