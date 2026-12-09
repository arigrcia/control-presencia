package software.ulpgc.attendance.attendanceservice.architecture.ports.out;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;

import java.time.LocalDate;
import java.util.List;

public interface ClockEventRepository {
    void save(ClockEvent event);

    List<ClockEvent> getByEmployeeAndDate(EmployeeId employee, LocalDate date);
}