package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public record RotatingShiftSchedule(LocalDate cycleStart, List<Optional<TimeSlot>> cycle) implements Schedule {
    public RotatingShiftSchedule {
        if (cycleStart == null) throw new IllegalArgumentException("Rotating shift schedule requires a cycle start");
        if (cycle == null || cycle.isEmpty()) throw new IllegalArgumentException("Rotating shift schedule requires at least one day in its cycle");
        cycle = List.copyOf(cycle);
    }

    @Override
    public List<WorkPeriod> calculatePeriods(LocalDate date) {
        int index = (int) Math.floorMod(ChronoUnit.DAYS.between(cycleStart, date), cycle.size());
        return cycle.get(index)
                .map(slot -> List.of(WorkPeriod.of(date, slot)))
                .orElse(List.of());
    }
}