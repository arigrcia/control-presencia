package software.ulpgc.attendance.buildingservice.architecture.usecases;

import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;

public final class RegisterBuildingUseCase {
    private final BuildingRepository buildings;

    public RegisterBuildingUseCase(BuildingRepository buildings) {
        this.buildings = buildings;
    }

    public void execute(Building building) {
        if (buildings.getById(building.id()).isPresent())
            throw new DomainException(ErrorCode.DuplicateBuilding, "Building already exists: " + building.id().value());
        buildings.save(building);
    }
}