package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.clockinclient.architecture.model.Presence;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class PresenceTest {
    private static final LocalDateTime MORNING = LocalDateTime.of(2026, 12, 7, 8, 12);
    private static final LocalDateTime AFTERNOON = LocalDateTime.of(2026, 12, 7, 15, 0);

    @Test
    @DisplayName("An employee without clock events has not clocked in")
    void employee_without_events_has_not_clocked_in() {
        assertThat(Presence.of(List.of()).state()).isEqualTo(Presence.State.NotClockedIn);
    }

    @Test
    @DisplayName("An employee whose last clock event is In is inside since then")
    void employee_is_inside_after_clocking_in() {
        Presence presence = Presence.of(List.of(new ClockEvent("E001", "B01", MORNING, ClockEvent.Type.In)));

        assertThat(presence).isEqualTo(new Presence(Presence.State.Inside, MORNING));
    }

    @Test
    @DisplayName("The latest clock event decides the presence whatever the order")
    void latest_event_decides_presence() {
        Presence presence = Presence.of(List.of(
                new ClockEvent("E001", "B01", AFTERNOON, ClockEvent.Type.Out),
                new ClockEvent("E001", "B01", MORNING, ClockEvent.Type.In)));

        assertThat(presence).isEqualTo(new Presence(Presence.State.Outside, AFTERNOON));
    }
}