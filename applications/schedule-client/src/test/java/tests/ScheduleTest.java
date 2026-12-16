package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.SplitSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ScheduleTest {

    @Test
    @DisplayName("Reads a rotating cycle where off means a day without work")
    void reads_rotating_cycle() {
        assertThat(RotatingShiftSchedule.cycleOf("07:00-15:00, off"))
                .containsExactly(Optional.of(TimeSlot.parse("07:00-15:00")), Optional.empty());
    }

    @Test
    @DisplayName("Reads the duty dates of an on-call schedule")
    void reads_duty_dates() {
        assertThat(OnCallSchedule.datesOf("2026-12-11, 2026-12-18"))
                .containsExactlyInAnyOrder(LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 18));
    }

    @Test
    @DisplayName("Rejects a split schedule whose second slot starts before the first one ends")
    void rejects_overlapping_split_schedule() {
        assertThatThrownBy(() -> new SplitSchedule(TimeSlot.parse("10:00-14:00"), TimeSlot.parse("13:00-17:00"), Set.of(DayOfWeek.MONDAY)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Accepts a split schedule whose second slot starts when the first one ends")
    void accepts_touching_split_schedule() {
        SplitSchedule schedule = new SplitSchedule(TimeSlot.parse("10:00-14:00"), TimeSlot.parse("14:00-18:00"), Set.of(DayOfWeek.MONDAY));

        assertThat(schedule.secondSlot()).isEqualTo(TimeSlot.parse("14:00-18:00"));
    }

    @Test
    @DisplayName("Rejects a continuous schedule without working days")
    void rejects_schedule_without_working_days() {
        assertThatThrownBy(() -> new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Continuous schedule requires working days");
    }

    @Test
    @DisplayName("Rejects an employee schedule that ends before it starts")
    void rejects_period_ending_before_start() {
        ContinuousSchedule schedule = new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.MONDAY));

        assertThatThrownBy(() -> new EmployeeSchedule("E001", schedule, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Employee schedule cannot end before it starts");
    }
}