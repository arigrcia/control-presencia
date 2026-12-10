package software.ulpgc.attendance.attendancequeryclient.architecture.ports;

import software.ulpgc.attendance.attendancequeryclient.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendancequeryclient.architecture.model.DailyEvaluation;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceGateway {
    List<DailyEvaluation> evaluations(String employee, LocalDate from, LocalDate to);

    List<ClockEvent> clockEvents(String employee, LocalDate date);
}