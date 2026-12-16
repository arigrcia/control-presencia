package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.domain.DomainException;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.attendanceservice.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.RotatingShiftSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.Schedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.SplitSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.model.TimeSlot;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ScheduleSerializer;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ScheduleSerializerTest {
    private static final TimeSlot MORNING = new TimeSlot(LocalTime.of(8, 0), LocalTime.of(15, 0));
    private static final TimeSlot NIGHT = new TimeSlot(LocalTime.of(22, 0), LocalTime.of(6, 0));
    private final ScheduleSerializer serializer = new ScheduleSerializer();

    private void assertRoundTrip(Schedule schedule) {
        assertThat(serializer.deserialize(serializer.serialize(schedule))).isEqualTo(schedule);
    }

    @Test
    @DisplayName("Writes the assigned schedules with their period, in the same format used to assign them")
    void writes_assigned_schedules() {
        EmployeeSchedule employeeSchedule = new EmployeeSchedule(new EmployeeId("E001"),
                new ContinuousSchedule(MORNING, Set.of(DayOfWeek.MONDAY)),
                new DateRange(LocalDate.of(2026, 12, 1), LocalDate.of(2027, 6, 30)));

        assertThat(serializer.serialize(List.of(employeeSchedule))).isEqualTo("[{\"schedule\":{\"type\":\"Continuous\","
                + "\"slot\":{\"start\":\"08:00\",\"end\":\"15:00\"},\"workingDays\":[\"MONDAY\"]},"
                + "\"start\":\"2026-12-01\",\"end\":\"2027-06-30\"}]");
    }

    @Test
    @DisplayName("Rejects a schedule without its time slot")
    void rejects_schedule_without_time_slot() {
        assertThatThrownBy(() -> serializer.deserialize("{\"type\":\"Continuous\",\"workingDays\":[\"MONDAY\"]}"))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.IncompleteData);
    }

    @Test
    @DisplayName("Serializes and deserializes a continuous schedule")
    void round_trips_continuous_schedule() {
        assertRoundTrip(new ContinuousSchedule(MORNING, EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)));
    }

    @Test
    @DisplayName("Serializes and deserializes a split schedule")
    void round_trips_split_schedule() {
        assertRoundTrip(new SplitSchedule(
                new TimeSlot(LocalTime.of(10, 0), LocalTime.of(14, 0)),
                new TimeSlot(LocalTime.of(19, 0), LocalTime.of(23, 0)),
                EnumSet.allOf(DayOfWeek.class)));
    }

    @Test
    @DisplayName("Serializes and deserializes a rotating shift schedule with a day off")
    void round_trips_rotating_shift_schedule() {
        assertRoundTrip(new RotatingShiftSchedule(LocalDate.of(2026, 12, 1),
                List.of(Optional.of(MORNING), Optional.of(NIGHT), Optional.empty())));
    }

    @Test
    @DisplayName("Serializes and deserializes an on-call schedule")
    void round_trips_on_call_schedule() {
        assertRoundTrip(new OnCallSchedule(LocalTime.of(20, 0), Duration.ofHours(12),
                Set.of(LocalDate.of(2026, 12, 24), LocalDate.of(2026, 12, 31))));
    }
}