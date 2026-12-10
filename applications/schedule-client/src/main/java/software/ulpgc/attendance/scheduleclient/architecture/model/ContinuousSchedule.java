package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.DayOfWeek;
import java.util.Set;

public record ContinuousSchedule(TimeSlot slot, Set<DayOfWeek> workingDays) implements Schedule {
    public ContinuousSchedule {
        if (slot == null) throw new IllegalArgumentException("Continuous schedule requires a time slot");
        if (workingDays == null || workingDays.isEmpty()) throw new IllegalArgumentException("Continuous schedule requires working days");
        workingDays = Set.copyOf(workingDays);
    }
}