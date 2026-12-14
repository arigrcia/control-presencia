package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonClockEventDeserializer;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class JsonClockEventDeserializerTest {
    private final JsonClockEventDeserializer deserializer = new JsonClockEventDeserializer(ZoneId.of("Atlantic/Canary"));

    private static String json(String ts, String type) {
        return "{\"ts\":\"" + ts + "\",\"ss\":\"qr-reader-01\",\"building\":\"B01\",\"employee\":\"E001\",\"type\":\"" + type + "\"}";
    }

    @Test
    @DisplayName("Deserializes a winter clock in to local time")
    void deserializes_winter_clock_in() {
        ClockEvent event = deserializer.deserialize(json("2026-12-07T08:00:00Z", "In"));

        assertThat(event).isEqualTo(new ClockEvent(new EmployeeId("E001"), "B01", "qr-reader-01",
                LocalDateTime.of(2026, 12, 7, 8, 0), ClockEvent.Type.In));
    }

    @Test
    @DisplayName("Deserializes a summer clock out to local time")
    void deserializes_summer_clock_out() {
        ClockEvent event = deserializer.deserialize(json("2026-07-01T07:00:00Z", "Out"));

        assertThat(event.time()).isEqualTo(LocalDateTime.of(2026, 7, 1, 8, 0));
        assertThat(event.type()).isEqualTo(ClockEvent.Type.Out);
    }

    @Test
    @DisplayName("Rejects a clock event with incomplete data")
    void rejects_incomplete_clock_event() {
        String incomplete = "{\"ts\":\"2026-12-07T08:00:00Z\",\"building\":\"B01\",\"type\":\"In\"}";

        assertThatThrownBy(() -> deserializer.deserialize(incomplete))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.IncompleteData);
    }

    @Test
    @DisplayName("Rejects an empty clock event")
    void rejects_empty_clock_event() {
        assertThatThrownBy(() -> deserializer.deserialize(""))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.IncompleteData);
    }

    @Test
    @DisplayName("Rejects a clock event without its source")
    void rejects_clock_event_without_source() {
        String withoutSource = "{\"ts\":\"2026-12-07T08:00:00Z\",\"building\":\"B01\",\"employee\":\"E001\",\"type\":\"In\"}";

        assertThatThrownBy(() -> deserializer.deserialize(withoutSource))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.IncompleteData);
    }
}