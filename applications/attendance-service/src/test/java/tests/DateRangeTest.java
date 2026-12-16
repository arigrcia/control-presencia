package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DateRangeTest {

    @Test
    @DisplayName("Iterates every day including start and end")
    void iterates_every_day_including_start_and_end() {
        List<LocalDate> days = new ArrayList<>();
        for (LocalDate day : new DateRange(LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 2))) days.add(day);

        assertThat(days).containsExactly(
                LocalDate.of(2026, 11, 29), LocalDate.of(2026, 11, 30),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2));
    }

    @Test
    @DisplayName("Counts the days of the range including start and end")
    void counts_days_including_start_and_end() {
        assertThat(new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).length()).isEqualTo(31);
    }

    @Test
    @DisplayName("Iterates a single day when start and end are equal")
    void iterates_single_day() {
        LocalDate day = LocalDate.of(2026, 12, 6);

        assertThat(new DateRange(day, day)).containsExactly(day);
    }

    @Test
    @DisplayName("Fails when asking for a day after the end")
    void fails_after_last_day() {
        LocalDate day = LocalDate.of(2026, 12, 6);
        Iterator<LocalDate> iterator = new DateRange(day, day).iterator();
        iterator.next();

        assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Rejects an end before the start")
    void rejects_end_before_start() {
        assertThatThrownBy(() -> new DateRange(LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 5)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}