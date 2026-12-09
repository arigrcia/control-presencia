package software.ulpgc.attendance.attendanceservice.architecture.domain;

public enum ErrorCode {
    EmployeeNotFound,
    DuplicateClockEvent,
    InconsistentClockEvent,
    ScheduleNotAssigned,
    DateOutOfRange,
    IncompleteData
}