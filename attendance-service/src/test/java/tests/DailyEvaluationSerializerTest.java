package tests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.DailyEvaluation;
import software.ulpgc.attendance.attendanceservice.architecture.model.DayStatus;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Incident;
import software.ulpgc.attendance.attendanceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.DailyEvaluationSerializer;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DailyEvaluationSerializerTest {
    private final DailyEvaluationSerializer serializer = new DailyEvaluationSerializer();

    @Test
    @DisplayName("Serializes a daily evaluation with its incidents")
    void serializes_daily_evaluation_with_incidents() {
        DailyEvaluation evaluation = new DailyEvaluation(new EmployeeId("E001"), LocalDate.of(2026, 12, 7),
                DayStatus.Present, Duration.ofHours(7), Duration.ofMinutes(390),
                List.of(new Incident(IncidentType.LateArrival, LocalDateTime.of(2026, 12, 7, 8, 30))));

        JsonObject json = JsonParser.parseString(serializer.serialize(evaluation)).getAsJsonObject();

        assertThat(json.get("employee").getAsString()).isEqualTo("E001");
        assertThat(json.get("status").getAsString()).isEqualTo("Present");
        assertThat(json.get("expectedMinutes").getAsLong()).isEqualTo(420);
        assertThat(json.get("workedMinutes").getAsLong()).isEqualTo(390);
        JsonObject incident = json.getAsJsonArray("incidents").get(0).getAsJsonObject();
        assertThat(incident.get("type").getAsString()).isEqualTo("LateArrival");
        assertThat(incident.get("time").getAsString()).isEqualTo("2026-12-07T08:30");
        assertThat(incident.get("justified").getAsBoolean()).isFalse();
    }
}