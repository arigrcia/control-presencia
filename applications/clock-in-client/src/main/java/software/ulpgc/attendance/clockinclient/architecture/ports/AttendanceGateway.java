package software.ulpgc.attendance.clockinclient.architecture.ports;

import software.ulpgc.attendance.clockinclient.architecture.model.ClockEvent;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceGateway {
    void register(ClockEvent event);

    List<ClockEvent> clockEvents(String employee, LocalDate date);
}