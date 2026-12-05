package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkPeriod;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class OnCallScheduleTest {
    private static final OnCallSchedule DOCTOR_ON_CALL = new OnCallSchedule(
            LocalTime.of(8, 0), Duration.ofHours(24),
            Set.of(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 12)));

    @Test
    @DisplayName("Returns a 24 hour period on a duty date")
    void returns_24_hour_period_on_duty_date() {
        assertThat(DOCTOR_ON_CALL.calculatePeriods(LocalDate.of(2026, 12, 5))).containsExactly(
                new WorkPeriod(LocalDateTime.of(2026, 12, 5, 8, 0), LocalDateTime.of(2026, 12, 6, 8, 0)));
    }

    @Test
    @DisplayName("Returns no work periods on a date without duty")
    void returns_no_periods_without_duty() {
        assertThat(DOCTOR_ON_CALL.calculatePeriods(LocalDate.of(2026, 12, 6))).isEmpty();
    }

    @Test
    @DisplayName("Rejects a zero length duty")
    void rejects_zero_length_duty() {
        assertThatThrownBy(() -> new OnCallSchedule(LocalTime.of(8, 0), Duration.ZERO, Set.of(LocalDate.of(2026, 12, 5))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}