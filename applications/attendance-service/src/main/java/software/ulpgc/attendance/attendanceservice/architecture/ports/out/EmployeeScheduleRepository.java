package software.ulpgc.attendance.attendanceservice.architecture.ports.out;

import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;

import java.util.List;

public interface EmployeeScheduleRepository {
    void save(EmployeeSchedule employeeSchedule);

    List<EmployeeSchedule> getByEmployee(EmployeeId employee);
}