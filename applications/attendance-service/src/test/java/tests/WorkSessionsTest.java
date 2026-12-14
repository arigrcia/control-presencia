package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.WorkSessions;
import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.WorkSession;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class WorkSessionsTest {
    private static final EmployeeId EMPLOYEE = new EmployeeId("E001");

    private static ClockEvent event(int hour, ClockEvent.Type type) {
        return new ClockEvent(EMPLOYEE, "B01", "qr-reader-01", time(hour), type);
    }

    private static LocalDateTime time(int hour) {
        return LocalDateTime.of(2026, 12, 7, hour, 0);
    }

    @Test
    @DisplayName("Groups a split day into two work sessions")
    void groups_split_day_into_two_sessions() {
        WorkSessions workSessions = WorkSessions.from(List.of(
                event(10, ClockEvent.Type.In), event(14, ClockEvent.Type.Out),
                event(19, ClockEvent.Type.In), event(23, ClockEvent.Type.Out)));

        assertThat(workSessions.sessions()).containsExactly(
                new WorkSession(time(10), time(14)),
                new WorkSession(time(19), time(23)));
        assertThat(workSessions.unclosedClockIn()).isEmpty();
    }

    @Test
    @DisplayName("Calculates the total worked time of the day")
    void calculates_total_worked_time() {
        WorkSessions workSessions = WorkSessions.from(List.of(
                event(10, ClockEvent.Type.In), event(14, ClockEvent.Type.Out),
                event(19, ClockEvent.Type.In), event(23, ClockEvent.Type.Out)));

        assertThat(workSessions.calculateWorkedTime()).isEqualTo(Duration.ofHours(8));
    }

    @Test
    @DisplayName("Detects a clock in without its clock out")
    void detects_clock_in_without_clock_out() {
        WorkSessions workSessions = WorkSessions.from(List.of(
                event(8, ClockEvent.Type.In), event(12, ClockEvent.Type.Out),
                event(13, ClockEvent.Type.In)));

        assertThat(workSessions.sessions()).containsExactly(new WorkSession(time(8), time(12)));
        assertThat(workSessions.unclosedClockIn()).contains(time(13));
    }
}