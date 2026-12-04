package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, LocalTime end) {
    public TimeSlot {
        if (start == null || end == null) throw new IllegalArgumentException("Time slot requires a start and an end");
        if (!start.isBefore(end)) throw new IllegalArgumentException("Time slot start must be before its end: " + start + "-" + end);
    }

    public boolean contains(LocalTime time) {
        return !time.isBefore(start) && time.isBefore(end);
    }

    public Duration duration() {
        return Duration.between(start, end);
    }
}