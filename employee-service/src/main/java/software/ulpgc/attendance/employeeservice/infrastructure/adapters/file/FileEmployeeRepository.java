package software.ulpgc.attendance.employeeservice.infrastructure.adapters.file;

import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;

public final class FileEmployeeRepository implements EmployeeRepository {
    private final Path file;
    private final EmployeeSerializer serializer;

    public FileEmployeeRepository(Path file, EmployeeSerializer serializer) {
        this.file = file;
        this.serializer = serializer;
    }

    @Override
    public synchronized void save(Employee employee) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, serializer.serialize(employee) + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save employee in " + file, e);
        }
    }

    @Override
    public synchronized Optional<Employee> getById(EmployeeId id) {
        return getAll().stream()
                .filter(employee -> employee.id().equals(id))
                .findFirst();
    }

    @Override
    public synchronized List<Employee> getAll() {
        if (!Files.exists(file)) return List.of();
        try (var lines = Files.lines(file)) {
            return lines.filter(line -> !line.isBlank())
                    .map(serializer::deserialize)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read employees from " + file, e);
        }
    }
}