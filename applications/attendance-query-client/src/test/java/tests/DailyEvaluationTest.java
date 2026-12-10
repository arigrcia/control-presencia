package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.Incident;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DailyEvaluationTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);

    @Test
    @DisplayName("A day has an incident type only if one of its incidents is of that type")
    void has_incident_type() {
        DailyEvaluation evaluation = new DailyEvaluation("E001", MONDAY, DailyEvaluation.Status.Present, 420, 408,
                List.of(new Incident(Incident.Type.LateArrival, MONDAY.atTime(8, 12), false)));

        assertThat(evaluation.has(Incident.Type.LateArrival)).isTrue();
        assertThat(evaluation.has(Incident.Type.EarlyDeparture)).isFalse();
    }
}