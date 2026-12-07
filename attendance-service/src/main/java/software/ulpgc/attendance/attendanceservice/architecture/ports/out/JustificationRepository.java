package software.ulpgc.attendance.attendanceservice.architecture.ports.out;

import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;

import java.util.List;

public interface JustificationRepository {
    void save(Justification justification);

    List<Justification> getByEmployee(EmployeeId employee);
}