package software.ulpgc.attendance.scheduleclient.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record OnCallSchedule(LocalTime start, Duration length, Set<LocalDate> dutyDates) implements Schedule {
    public OnCallSchedule {
        if (start == null) throw new IllegalArgumentException("On-call schedule requires a start time");
        if (length == null || length.isZero() || length.isNegative())
            throw new IllegalArgumentException("On-call schedule requires a positive length");
        if (dutyDates == null || dutyDates.isEmpty()) throw new IllegalArgumentException("On-call schedule requires duty dates");
        dutyDates = Set.copyOf(dutyDates);
    }

    public static Set<LocalDate> datesOf(String text) {
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .map(LocalDate::parse)
                .collect(Collectors.toSet());
    }
}