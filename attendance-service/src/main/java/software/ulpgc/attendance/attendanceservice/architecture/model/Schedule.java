package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;
import java.util.List;

public interface Schedule {
    List<WorkPeriod> calculatePeriods(LocalDate date);
}