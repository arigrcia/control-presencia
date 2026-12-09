package software.ulpgc.attendance.buildingservice.architecture.ports.out;

import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;

import java.util.List;
import java.util.Optional;

public interface BuildingRepository {
    void save(Building building);

    Optional<Building> getById(BuildingId id);

    List<Building> getAll();
}