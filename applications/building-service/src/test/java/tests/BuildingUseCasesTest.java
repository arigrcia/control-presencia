package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.buildingservice.architecture.domain.DomainException;
import software.ulpgc.attendance.buildingservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;
import software.ulpgc.attendance.buildingservice.architecture.usecases.GetBuildingUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.ListBuildingsUseCase;
import software.ulpgc.attendance.buildingservice.architecture.usecases.RegisterBuildingUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BuildingUseCasesTest {
    private static final Building OFFICE_BUILDING = new Building(new BuildingId("B01"), "Office Test Building");
    private final TestBuildingRepository buildings = new TestBuildingRepository();
    private final RegisterBuildingUseCase registerBuilding = new RegisterBuildingUseCase(buildings);

    @Test
    @DisplayName("Registers a new building")
    void registers_new_building() {
        registerBuilding.execute(OFFICE_BUILDING);

        assertThat(buildings.getById(OFFICE_BUILDING.id())).contains(OFFICE_BUILDING);
    }

    @Test
    @DisplayName("Rejects a duplicate building")
    void rejects_duplicate_building() {
        registerBuilding.execute(OFFICE_BUILDING);

        assertThatThrownBy(() -> registerBuilding.execute(new Building(new BuildingId("B01"), "Another Building")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DuplicateBuilding);
        assertThat(buildings.getById(OFFICE_BUILDING.id())).contains(OFFICE_BUILDING);
    }

    @Test
    @DisplayName("Rejects getting an unknown building")
    void rejects_unknown_building() {
        assertThatThrownBy(() -> new GetBuildingUseCase(buildings).execute(new BuildingId("B999")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.BuildingNotFound);
    }

    @Test
    @DisplayName("Lists buildings ordered by id")
    void lists_buildings_ordered_by_id() {
        Building restaurantBuilding = new Building(new BuildingId("B02"), "Restaurant Test Building");
        registerBuilding.execute(restaurantBuilding);
        registerBuilding.execute(OFFICE_BUILDING);

        assertThat(new ListBuildingsUseCase(buildings).execute()).containsExactly(OFFICE_BUILDING, restaurantBuilding);
    }

    private static final class TestBuildingRepository implements BuildingRepository {
        private final Map<BuildingId, Building> buildings = new HashMap<>();

        @Override
        public void save(Building building) {
            buildings.put(building.id(), building);
        }

        @Override
        public Optional<Building> getById(BuildingId id) {
            return Optional.ofNullable(buildings.get(id));
        }

        @Override
        public List<Building> getAll() {
            return List.copyOf(buildings.values());
        }
    }
}