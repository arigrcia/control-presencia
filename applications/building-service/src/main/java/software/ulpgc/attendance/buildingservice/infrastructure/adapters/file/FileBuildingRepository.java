package software.ulpgc.attendance.buildingservice.infrastructure.adapters.file;

import software.ulpgc.attendance.buildingservice.architecture.model.Building;
import software.ulpgc.attendance.buildingservice.architecture.model.BuildingId;
import software.ulpgc.attendance.buildingservice.architecture.ports.out.BuildingRepository;
import software.ulpgc.attendance.buildingservice.infrastructure.adapters.json.BuildingSerializer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;

public final class FileBuildingRepository implements BuildingRepository {
    private final Path file;
    private final BuildingSerializer serializer;

    public FileBuildingRepository(Path file, BuildingSerializer serializer) {
        this.file = file;
        this.serializer = serializer;
    }

    @Override
    public synchronized void save(Building building) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, serializer.serialize(building) + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save building in " + file, e);
        }
    }

    @Override
    public synchronized Optional<Building> getById(BuildingId id) {
        return getAll().stream()
                .filter(building -> building.id().equals(id))
                .findFirst();
    }

    @Override
    public synchronized List<Building> getAll() {
        if (!Files.exists(file)) return List.of();
        try (var lines = Files.lines(file)) {
            return lines.filter(line -> !line.isBlank())
                    .map(serializer::deserialize)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read buildings from " + file, e);
        }
    }
}