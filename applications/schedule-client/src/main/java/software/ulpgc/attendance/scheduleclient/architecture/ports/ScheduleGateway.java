package software.ulpgc.attendance.scheduleclient.architecture.ports;

import software.ulpgc.attendance.scheduleclient.architecture.model.EmployeeSchedule;

public interface ScheduleGateway {
    void assign(EmployeeSchedule employeeSchedule);
}