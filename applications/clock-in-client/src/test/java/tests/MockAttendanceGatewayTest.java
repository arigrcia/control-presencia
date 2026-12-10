package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.infrastructure.adapters.MockAttendanceGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class MockAttendanceGatewayTest {

    @Test
    @DisplayName("Returns only the clock events of the employee and day, ordered by time")
    void returns_events_of_employee_and_day() {
        MockAttendanceGateway gateway = new MockAttendanceGateway();
        ClockEvent in = new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 7, 8, 0), ClockEvent.Type.In);
        ClockEvent out = new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 7, 15, 0), ClockEvent.Type.Out);
        gateway.register(out);
        gateway.register(in);
        gateway.register(new ClockEvent("E002", "B01", LocalDateTime.of(2026, 12, 7, 9, 0), ClockEvent.Type.In));
        gateway.register(new ClockEvent("E001", "B01", LocalDateTime.of(2026, 12, 8, 8, 0), ClockEvent.Type.In));

        assertThat(gateway.clockEvents("E001", LocalDate.of(2026, 12, 7))).containsExactly(in, out);
    }
}