package software.ulpgc.attendance.buildingservice.architecture.usecases;

import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;

public final class GetBuildingUseCase {
    private final BuildingRepository buildings;

    public GetBuildingUseCase(BuildingRepository buildings) {
        this.buildings = buildings;
    }

    public Building execute(BuildingId id) {
        return buildings.getById(id)
                .orElseThrow(() -> new DomainException(ErrorCode.BuildingNotFound, "Building not found: " + id.value()));
    }
}