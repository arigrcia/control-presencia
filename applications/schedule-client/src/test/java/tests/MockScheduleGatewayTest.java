package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleclient.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.scheduleclient.architecture.model.TimeSlot;
import software.ulpgc.attendance.scheduleclient.infrastructure.adapters.MockScheduleGateway;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class MockScheduleGatewayTest {

    @Test
    @DisplayName("Keeps the schedules assigned through it")
    void keeps_assigned_schedules() {
        MockScheduleGateway gateway = new MockScheduleGateway();
        EmployeeSchedule schedule = new EmployeeSchedule("E001",
                new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.MONDAY)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 6, 30));

        gateway.assign(schedule);

        assertThat(gateway.assigned()).containsExactly(schedule);
    }

    @Test
    @DisplayName("Returns only the schedules of the requested employee")
    void returns_schedules_of_employee() {
        MockScheduleGateway gateway = new MockScheduleGateway();
        EmployeeSchedule office = scheduleOf("E001");
        gateway.assign(office);
        gateway.assign(scheduleOf("E002"));

        assertThat(gateway.schedules("E001")).containsExactly(office);
    }

    private static EmployeeSchedule scheduleOf(String employee) {
        return new EmployeeSchedule(employee,
                new ContinuousSchedule(TimeSlot.parse("08:00-15:00"), Set.of(DayOfWeek.MONDAY)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 6, 30));
    }
}