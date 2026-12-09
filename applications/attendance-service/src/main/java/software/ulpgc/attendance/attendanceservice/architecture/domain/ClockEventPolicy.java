package software.ulpgc.attendance.attendanceservice.architecture.domain;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;

import java.util.List;

public final class ClockEventPolicy {

    public void validate(List<ClockEvent> previousEvents, ClockEvent event) {
        if (previousEvents.isEmpty()) {
            if (event.type() == ClockEvent.Type.Out)
                throw new DomainException(ErrorCode.InconsistentClockEvent, "Clock out without a previous clock in");
            return;
        }
        ClockEvent lastEvent = previousEvents.getLast();
        if (!event.time().isAfter(lastEvent.time()))
            throw new DomainException(ErrorCode.InconsistentClockEvent, "Clock event must be after the last one at " + lastEvent.time());
        if (event.type() == lastEvent.type())
            throw new DomainException(ErrorCode.DuplicateClockEvent, "Duplicate clock event of type " + event.type());
    }
}