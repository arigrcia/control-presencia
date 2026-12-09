package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class RotatingShiftScheduleTest {
    private static final Optional<TimeSlot> MORNING = Optional.of(new TimeSlot(LocalTime.of(6, 0), LocalTime.of(14, 0)));
    private static final Optional<TimeSlot> AFTERNOON = Optional.of(new TimeSlot(LocalTime.of(14, 0), LocalTime.of(22, 0)));
    private static final Optional<TimeSlot> NIGHT = Optional.of(new TimeSlot(LocalTime.of(22, 0), LocalTime.of(6, 0)));
    private static final Optional<TimeSlot> REST = Optional.empty();
    private static final LocalDate CYCLE_START = LocalDate.of(2026, 11, 30);
    private static final RotatingShiftSchedule HOSPITAL_NURSE =
            new RotatingShiftSchedule(CYCLE_START, List.of(MORNING, AFTERNOON, NIGHT, REST, REST));

    @Test
    @DisplayName("Returns the morning shift on the first day of the cycle")
    void returns_morning_shift_on_first_day() {
        assertThat(HOSPITAL_NURSE.calculatePeriods(CYCLE_START)).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 11, 30, 6, 0), LocalDateTime.of(2026, 11, 30, 14, 0)));
    }

    @Test
    @DisplayName("Returns a night shift that ends the next day")
    void returns_night_shift_ending_next_day() {
        assertThat(HOSPITAL_NURSE.calculatePeriods(LocalDate.of(2026, 12, 2))).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 12, 2, 22, 0), LocalDateTime.of(2026, 12, 3, 6, 0)));
    }

    @Test
    @DisplayName("Returns no work periods on a rest day")
    void returns_no_periods_on_rest_day() {
        assertThat(HOSPITAL_NURSE.calculatePeriods(LocalDate.of(2026, 12, 3))).isEmpty();
    }

    @Test
    @DisplayName("Repeats the cycle after its last day")
    void repeats_cycle_after_last_day() {
        assertThat(HOSPITAL_NURSE.calculatePeriods(LocalDate.of(2026, 12, 5))).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 12, 5, 6, 0), LocalDateTime.of(2026, 12, 5, 14, 0)));
    }

    @Test
    @DisplayName("Works for dates before the cycle start")
    void works_for_dates_before_cycle_start() {
        assertThat(HOSPITAL_NURSE.calculatePeriods(LocalDate.of(2026, 11, 29))).isEmpty();
    }
}