package software.ulpgc.attendance.employeeservice.architecture.ports.out;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;

public interface EmployeePublisher {
    void publish(Employee employee);
}