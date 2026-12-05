package software.ulpgc.attendance.attendanceservice.architecture.model;

import java.time.LocalDate;
import java.util.List;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingShiftSchedule, OnCallSchedule {
    List<WorkPeriod> calculatePeriods(LocalDate date);
}