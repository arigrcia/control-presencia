package software.ulpgc.attendance.employeeservice.infrastructure.adapters.spark;

import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;

public final class HttpStatusMapper {

    public int statusOf(ErrorCode code) {
        return switch (code) {
            case EmployeeNotFound -> 404;
            case DuplicateEmployee -> 409;
            case IncompleteData -> 400;
        };
    }
}