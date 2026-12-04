package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, LocalTime end) {
    public TimeSlot {
        if (start == null || end == null) throw new IllegalArgumentException("Time slot requires a start and an end");
        if (start.equals(end)) throw new IllegalArgumentException("Time slot start and end cannot be equal: " + start);
    }

    public boolean crossesMidnight() {
        return end.isBefore(start);
    }

    public boolean contains(LocalTime time) {
        if (crossesMidnight()) return !time.isBefore(start) || time.isBefore(end);
        return !time.isBefore(start) && time.isBefore(end);
    }

    public Duration duration() {
        Duration duration = Duration.between(start, end);
        return crossesMidnight() ? duration.plusDays(1) : duration;
    }
}