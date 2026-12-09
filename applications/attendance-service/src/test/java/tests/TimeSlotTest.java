package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;

import java.time.Duration;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

public class TimeSlotTest {
    private static final TimeSlot OFFICE_HOURS = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));

    @Test
    @DisplayName("Contains a time inside the slot including its start")
    void contains_time_inside_slot() {
        assertThat(OFFICE_HOURS.contains(LocalTime.of(8, 0))).isTrue();
        assertThat(OFFICE_HOURS.contains(LocalTime.of(12, 30))).isTrue();
    }

    @Test
    @DisplayName("Does not contain its end or a time outside the slot")
    void does_not_contain_end_or_outside_time() {
        assertThat(OFFICE_HOURS.contains(LocalTime.of(15, 0))).isFalse();
        assertThat(OFFICE_HOURS.contains(LocalTime.of(7, 59))).isFalse();
    }

    @Test
    @DisplayName("Returns the duration of the slot")
    void returns_duration() {
        assertThat(OFFICE_HOURS.duration()).isEqualTo(Duration.ofHours(7));
    }

    @Test
    @DisplayName("Supports a night shift that crosses midnight")
    void supports_night_shift_crossing_midnight() {
        TimeSlot nightShift = new TimeSlot(LocalTime.of(22, 0), LocalTime.of(6, 0));

        assertThat(nightShift.contains(LocalTime.of(23, 0))).isTrue();
        assertThat(nightShift.contains(LocalTime.of(3, 0))).isTrue();
        assertThat(nightShift.contains(LocalTime.of(12, 0))).isFalse();
        assertThat(nightShift.duration()).isEqualTo(Duration.ofHours(8));
    }
}