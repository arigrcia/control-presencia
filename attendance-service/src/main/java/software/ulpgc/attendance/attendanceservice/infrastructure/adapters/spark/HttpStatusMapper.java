package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark;

import software.ulpgc.attendance.attendanceservice.architecture.domain.ErrorCode;

public final class HttpStatusMapper {

    public int statusOf(ErrorCode code) {
        return switch (code) {
            case EmployeeNotFound, ScheduleNotAssigned -> 404;
            case DuplicateClockEvent, InconsistentClockEvent -> 409;
            case DateOutOfRange -> 422;
            case IncompleteData -> 400;
        };
    }
}