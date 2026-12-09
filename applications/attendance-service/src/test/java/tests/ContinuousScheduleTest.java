package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ContinuousScheduleTest {
    private static final Set<DayOfWeek> WEEKDAYS = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
    private static final ContinuousSchedule OFFICE =
            new ContinuousSchedule(new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), WEEKDAYS);

    @Test
    @DisplayName("Returns one work period on a working day")
    void returns_one_period_on_working_day() {
        LocalDate friday = LocalDate.of(2026, 12, 4);

        assertThat(OFFICE.calculatePeriods(friday)).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 12, 4, 8, 0), LocalDateTime.of(2026, 12, 4, 15, 0)));
    }

    @Test
    @DisplayName("Returns no work periods on a day off")
    void returns_no_periods_on_day_off() {
        LocalDate saturday = LocalDate.of(2026, 12, 5);

        assertThat(OFFICE.calculatePeriods(saturday)).isEmpty();
    }

    @Test
    @DisplayName("Keeps its working days when the original set changes")
    void keeps_working_days_when_original_set_changes() {
        Set<DayOfWeek> days = EnumSet.of(DayOfWeek.MONDAY);
        ContinuousSchedule schedule = new ContinuousSchedule(new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)), days);

        days.add(DayOfWeek.SATURDAY);

        assertThat(schedule.workingDays()).containsExactly(DayOfWeek.MONDAY);
    }
}