package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.file.FileBuildingRepository;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.json.BuildingSerializer;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileBuildingRepositoryTest {
    private static final Building OFFICE_BUILDING = new Building(new BuildingId("B01"), "Office Test Building");
    private static final Building RESTAURANT_BUILDING = new Building(new BuildingId("B02"), "Restaurant Test Building");

    @TempDir
    Path folder;

    private FileBuildingRepository repositoryIn(Path file) {
        return new FileBuildingRepository(file, new BuildingSerializer());
    }

    @Test
    @DisplayName("Returns no buildings when the file does not exist yet")
    void returns_no_buildings_without_file() {
        assertThat(repositoryIn(folder.resolve("buildings.jsonl")).getAll()).isEmpty();
    }

    @Test
    @DisplayName("Keeps buildings saved by a previous repository")
    void keeps_buildings_between_repositories() {
        Path file = folder.resolve("data").resolve("buildings.jsonl");
        repositoryIn(file).save(OFFICE_BUILDING);
        repositoryIn(file).save(RESTAURANT_BUILDING);

        FileBuildingRepository reopened = repositoryIn(file);

        assertThat(reopened.getAll()).containsExactly(OFFICE_BUILDING, RESTAURANT_BUILDING);
        assertThat(reopened.getById(new BuildingId("B02"))).contains(RESTAURANT_BUILDING);
        assertThat(reopened.getById(new BuildingId("B999"))).isEmpty();
    }
}