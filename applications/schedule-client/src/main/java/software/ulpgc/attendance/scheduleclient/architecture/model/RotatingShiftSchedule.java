package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public record RotatingShiftSchedule(LocalDate cycleStart, List<Optional<TimeSlot>> cycle) implements Schedule {
    private static final String DAY_OFF = "off";

    public RotatingShiftSchedule {
        if (cycleStart == null) throw new IllegalArgumentException("Rotating shift schedule requires a cycle start");
        if (cycle == null || cycle.isEmpty()) throw new IllegalArgumentException("Rotating shift schedule requires a cycle");
        cycle = List.copyOf(cycle);
    }

    public static List<Optional<TimeSlot>> cycleOf(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .map(day -> day.equalsIgnoreCase(DAY_OFF) ? Optional.<TimeSlot>empty() : Optional.of(TimeSlot.parse(day)))
                .toList();
    }
}