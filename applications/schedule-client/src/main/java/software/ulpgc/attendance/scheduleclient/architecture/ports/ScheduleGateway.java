package software.ulpgc.attendance.scheduleclient.architecture.ports;

import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;

import java.util.List;

public interface ScheduleGateway {
    void assign(EmployeeSchedule employeeSchedule);

    List<EmployeeSchedule> schedules(String employee);
}