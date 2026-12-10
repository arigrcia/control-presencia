package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.DayOfWeek;
import java.util.Set;

public record SplitSchedule(TimeSlot firstSlot, TimeSlot secondSlot, Set<DayOfWeek> workingDays) implements Schedule {
    public SplitSchedule {
        if (firstSlot == null || secondSlot == null) throw new IllegalArgumentException("Split schedule requires two time slots");
        if (!firstSlot.end().isBefore(secondSlot.start()))
            throw new IllegalArgumentException("The second slot of a split schedule must start after the first one ends");
        if (workingDays == null || workingDays.isEmpty()) throw new IllegalArgumentException("Split schedule requires working days");
        workingDays = Set.copyOf(workingDays);
    }
}