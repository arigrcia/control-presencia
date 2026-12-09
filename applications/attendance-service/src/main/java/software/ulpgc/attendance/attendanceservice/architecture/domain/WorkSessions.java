package software.ulpgc.attendance.attendanceservice.architecture.domain;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkSession;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record WorkSessions(List<WorkSession> sessions, Optional<LocalDateTime> unclosedClockIn) {
    public WorkSessions {
        if (sessions == null || unclosedClockIn == null) throw new IllegalArgumentException("Work sessions require sessions and an unclosed clock in");
        sessions = List.copyOf(sessions);
    }

    public static WorkSessions from(List<ClockEvent> events) {
        List<WorkSession> sessions = new ArrayList<>();
        LocalDateTime openClockIn = null;
        for (ClockEvent event : events) {
            if (event.type() == ClockEvent.Type.In) {
                openClockIn = event.time();
            } else if (openClockIn != null) {
                sessions.add(new WorkSession(openClockIn, event.time()));
                openClockIn = null;
            }
        }
        return new WorkSessions(sessions, Optional.ofNullable(openClockIn));
    }

    public Duration calculateWorkedTime() {
        return sessions.stream()
                .map(WorkSession::duration)
                .reduce(Duration.ZERO, Duration::plus);
    }
}