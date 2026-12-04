package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.SplitSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SplitScheduleTest {
    private static final Set<DayOfWeek> TUESDAY_TO_SUNDAY = EnumSet.range(DayOfWeek.TUESDAY, DayOfWeek.SUNDAY);
    private static final TimeSlot LUNCH = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(14, 0));
    private static final TimeSlot DINNER = new TimeSlot(LocalTime.of(19, 0), LocalTime.of(23, 0));
    private static final SplitSchedule RESTAURANT = new SplitSchedule(LUNCH, DINNER, TUESDAY_TO_SUNDAY);

    @Test
    @DisplayName("Returns two work periods on a working day")
    void returns_two_periods_on_working_day() {
        LocalDate saturday = LocalDate.of(2026, 12, 5);

        assertThat(RESTAURANT.calculatePeriods(saturday)).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 12, 5, 10, 0), LocalDateTime.of(2026, 12, 5, 14, 0)),
                new WorkPeriod(LocalDateTime.of(2026, 12, 5, 19, 0), LocalDateTime.of(2026, 12, 5, 23, 0)));
    }

    @Test
    @DisplayName("Returns no work periods on a day off")
    void returns_no_periods_on_day_off() {
        LocalDate monday = LocalDate.of(2026, 12, 7);

        assertThat(RESTAURANT.calculatePeriods(monday)).isEmpty();
    }

    @Test
    @DisplayName("Allows a second slot that ends after midnight")
    void allows_second_slot_ending_after_midnight() {
        SplitSchedule lateDinner = new SplitSchedule(LUNCH, new TimeSlot(LocalTime.of(20, 0), LocalTime.of(1, 0)), TUESDAY_TO_SUNDAY);

        assertThat(lateDinner.calculatePeriods(LocalDate.of(2026, 12, 5)).get(1).end())
                .isEqualTo(LocalDateTime.of(2026, 12, 6, 1, 0));
    }

    @Test
    @DisplayName("Rejects overlapping slots")
    void rejects_overlapping_slots() {
        TimeSlot overlapping = new TimeSlot(LocalTime.of(13, 0), LocalTime.of(17, 0));

        assertThatThrownBy(() -> new SplitSchedule(LUNCH, overlapping, TUESDAY_TO_SUNDAY))
                .isInstanceOf(IllegalArgumentException.class);
    }
}