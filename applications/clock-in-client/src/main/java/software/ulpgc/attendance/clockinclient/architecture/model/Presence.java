package software.ulpgc.attendance.clockinclient.architecture.model;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record Presence(State state, LocalDateTime since) {
    public static Presence of(List<ClockEvent> events) {
        return events.stream()
                .max(Comparator.comparing(ClockEvent::time))
                .map(last -> new Presence(stateAfter(last), last.time()))
                .orElse(new Presence(State.NotClockedIn, null));
    }

    private static State stateAfter(ClockEvent event) {
        return event.type() == ClockEvent.Type.In ? State.Inside : State.Outside;
    }

    public enum State {
        Inside, Outside, NotClockedIn
    }
}