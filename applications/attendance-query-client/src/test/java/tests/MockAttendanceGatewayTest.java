package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.infrastructure.adapters.MockAttendanceGateway;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MockAttendanceGatewayTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);

    @Test
    @DisplayName("Returns only the evaluations of the employee inside the period, ordered by date")
    void returns_evaluations_of_employee_in_period() {
        DailyEvaluation monday = evaluation("E001", MONDAY);
        DailyEvaluation tuesday = evaluation("E001", MONDAY.plusDays(1));
        MockAttendanceGateway gateway = new MockAttendanceGateway(List.of(
                tuesday, monday, evaluation("E002", MONDAY), evaluation("E001", MONDAY.plusDays(7))), List.of());

        assertThat(gateway.evaluations("E001", MONDAY, MONDAY.plusDays(4))).containsExactly(monday, tuesday);
    }

    private static DailyEvaluation evaluation(String employee, LocalDate date) {
        return new DailyEvaluation(employee, date, DailyEvaluation.Status.Present, 420, 420, List.of());
    }
}