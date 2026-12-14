package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ClockEventPolicy;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ClockEventPolicyTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");
    private static final ClockEvent MORNING_IN = event(8, 0, ClockEvent.Type.In);
    private final ClockEventPolicy policy = new ClockEventPolicy();

    private static ClockEvent event(int hour, int minute, ClockEvent.Type type) {
        return new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", LocalDateTime.of(2026, 12, 7, hour, minute), type);
    }

    @Test
    @DisplayName("Accepts a first clock in")
    void accepts_first_clock_in() {
        assertThatCode(() -> policy.validate(List.of(), MORNING_IN)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Accepts a clock out after a clock in")
    void accepts_clock_out_after_clock_in() {
        assertThatCode(() -> policy.validate(List.of(MORNING_IN), event(15, 0, ClockEvent.Type.Out)))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Rejects a clock out without a previous clock in")
    void rejects_clock_out_without_clock_in() {
        assertThatThrownBy(() -> policy.validate(List.of(), event(15, 0, ClockEvent.Type.Out)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.InconsistentClockEvent)
                .hasMessageContaining("without a previous clock in");
    }

    @Test
    @DisplayName("Rejects a duplicate clock in")
    void rejects_duplicate_clock_in() {
        assertThatThrownBy(() -> policy.validate(List.of(MORNING_IN), event(8, 5, ClockEvent.Type.In)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DuplicateClockEvent)
                .hasMessageContaining("Duplicate");
    }

    @Test
    @DisplayName("Rejects a clock event earlier than the last one")
    void rejects_event_earlier_than_last_one() {
        assertThatThrownBy(() -> policy.validate(List.of(MORNING_IN), event(7, 30, ClockEvent.Type.Out)))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.InconsistentClockEvent)
                .hasMessageContaining("after the last one");
    }
}