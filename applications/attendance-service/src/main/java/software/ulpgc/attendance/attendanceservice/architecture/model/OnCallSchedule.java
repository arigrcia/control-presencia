package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public record OnCallSchedule(LocalTime start, Duration length, Set<LocalDate> dutyDates) implements Schedule {
    public OnCallSchedule {
        if (start == null) throw new IllegalArgumentException("On-call schedule requires a start time");
        if (length == null || length.isZero() || length.isNegative()) throw new IllegalArgumentException("On-call schedule requires a positive length");
        if (dutyDates == null || dutyDates.isEmpty()) throw new IllegalArgumentException("On-call schedule requires duty dates");
        dutyDates = Set.copyOf(dutyDates);
    }

    @Override
    public List<WorkPeriod> calculatePeriods(LocalDate date) {
        if (!dutyDates.contains(date)) return List.of();
        LocalDateTime dutyStart = date.atTime(start);
        return List.of(new WorkPeriod(dutyStart, dutyStart.plus(length)));
    }
}