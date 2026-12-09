package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ContinuousSchedule(TimeSlot slot, Set<DayOfWeek> workingDays) implements Schedule {
    public ContinuousSchedule {
        if (slot == null) throw new IllegalArgumentException("Continuous schedule requires a time slot");
        if (workingDays == null || workingDays.isEmpty()) throw new IllegalArgumentException("Continuous schedule requires working days");
        workingDays = Set.copyOf(workingDays);
    }

    @Override
    public List<WorkPeriod> calculatePeriods(LocalDate date) {
        if (!workingDays.contains(date.getDayOfWeek())) return List.of();
        return List.of(WorkPeriod.of(date, slot));
    }
}