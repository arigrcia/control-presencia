package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record WorkPeriod(LocalDateTime start, LocalDateTime end) {
    public WorkPeriod {
        if (start == null || end == null) throw new IllegalArgumentException("Work period requires a start and an end");
        if (!start.isBefore(end)) throw new IllegalArgumentException("Work period start must be before its end: " + start + " - " + end);
    }

    public static WorkPeriod of(LocalDate date, TimeSlot slot) {
        LocalDate endDate = slot.crossesMidnight() ? date.plusDays(1) : date;
        return new WorkPeriod(date.atTime(slot.start()), endDate.atTime(slot.end()));
    }

    public Duration duration() {
        return Duration.between(start, end);
    }
}