package software.ulpgc.attendance.buildingservice.infrastructure.adapters.spark;

import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;

public final class HttpStatusMapper {

    public int statusOf(ErrorCode code) {
        return switch (code) {
            case BuildingNotFound -> 404;
            case DuplicateBuilding -> 409;
            case IncompleteData -> 400;
        };
    }
}