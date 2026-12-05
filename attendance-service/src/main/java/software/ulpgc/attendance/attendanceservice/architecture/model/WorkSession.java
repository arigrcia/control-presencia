package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDateTime;

public record WorkSession(LocalDateTime clockIn, LocalDateTime clockOut) {
    public WorkSession {
        if (clockIn == null || clockOut == null) throw new IllegalArgumentException("Work session requires a clock in and a clock out");
        if (!clockIn.isBefore(clockOut)) throw new IllegalArgumentException("Work session clock in must be before its clock out");
    }

    public Duration duration() {
        return Duration.between(clockIn, clockOut);
    }
}