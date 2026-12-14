package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ClockEventSerializer;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ClockEventSerializerTest {

    @Test
    @DisplayName("Serializes the clock events of a day as a JSON array")
    void serializes_clock_events() {
        ClockEvent in = new ClockEvent(new EmployeeId("E001"), "B01", "qr-reader-01", LocalDateTime.of(2026, 12, 7, 8, 12), ClockEvent.Type.In);

        assertThat(new ClockEventSerializer().serialize(List.of(in)))
                .isEqualTo("[{\"employee\":\"E001\",\"building\":\"B01\",\"source\":\"qr-reader-01\",\"time\":\"2026-12-07T08:12\",\"type\":\"In\"}]");
    }
}