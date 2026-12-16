package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Iterator;
import java.util.NoSuchElementException;

public record DateRange(LocalDate start, LocalDate end) implements Iterable<LocalDate> {
    public DateRange {
        if (start == null || end == null) throw new IllegalArgumentException("Date range requires a start and an end");
        if (end.isBefore(start)) throw new IllegalArgumentException("Date range end cannot be before its start: " + start + " - " + end);
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end);
    }

    public long length() {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }

    @Override
    public Iterator<LocalDate> iterator() {
        return new Iterator<>() {
            private LocalDate current = start;

            @Override
            public boolean hasNext() {
                return !current.isAfter(end);
            }

            @Override
            public LocalDate next() {
                if (!hasNext()) throw new NoSuchElementException("No more dates in range");
                LocalDate date = current;
                current = current.plusDays(1);
                return date;
            }
        };
    }
}