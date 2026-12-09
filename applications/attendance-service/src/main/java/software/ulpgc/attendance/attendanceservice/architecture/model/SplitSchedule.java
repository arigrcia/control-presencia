package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record SplitSchedule(TimeSlot firstSlot, TimeSlot secondSlot, Set<DayOfWeek> workingDays) implements Schedule {
    public SplitSchedule {
        if (firstSlot == null || secondSlot == null) throw new IllegalArgumentException("Split schedule requires two time slots");
        if (firstSlot.crossesMidnight() || secondSlot.start().isBefore(firstSlot.end()))
            throw new IllegalArgumentException("Split schedule second slot must start after the first one ends");
        if (workingDays == null || workingDays.isEmpty()) throw new IllegalArgumentException("Split schedule requires working days");
        workingDays = Set.copyOf(workingDays);
    }

    @Override
    public List<WorkPeriod> calculatePeriods(LocalDate date) {
        if (!workingDays.contains(date.getDayOfWeek())) return List.of();
        return List.of(WorkPeriod.of(date, firstSlot), WorkPeriod.of(date, secondSlot));
    }
}