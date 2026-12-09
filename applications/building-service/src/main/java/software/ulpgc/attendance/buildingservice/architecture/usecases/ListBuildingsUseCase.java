package software.ulpgc.attendance.buildingservice.architecture.usecases;

import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;

import java.util.Comparator;
import java.util.List;

public final class ListBuildingsUseCase {
    private final BuildingRepository buildings;

    public ListBuildingsUseCase(BuildingRepository buildings) {
        this.buildings = buildings;
    }

    public List<Building> execute() {
        return buildings.getAll().stream()
                .sorted(Comparator.comparing(building -> building.id().value()))
                .toList();
    }
}