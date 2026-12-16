package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;

import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TimeSlotTest {

    @Test
    @DisplayName("Parses a time slot written as start-end")
    void parses_time_slot() {
        assertThat(TimeSlot.parse(" 08:00 - 15:00 ")).isEqualTo(new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0)));
    }

    @Test
    @DisplayName("Is written in the same format it is parsed from")
    void is_written_as_start_end() {
        assertThat(TimeSlot.parse("08:00-15:00")).hasToString("08:00-15:00");
    }

    @Test
    @DisplayName("Rejects a time slot without a separator")
    void rejects_slot_without_separator() {
        assertThatThrownBy(() -> TimeSlot.parse("08:00"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Time slot must look like 08:00-15:00: 08:00");
    }
}