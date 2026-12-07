package software.ulpgc.attendance.attendanceservice.architecture.ports.processing;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;

public interface ClockEventDeserializer {
    ClockEvent deserialize(String json);
}