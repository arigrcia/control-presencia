package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.file.FileEmployeeRepository;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

public class FileEmployeeRepositoryTest {
    private static final Employee OFFICE_EMPLOYEE = new Employee(new EmployeeId("E001"), "Office Test Employee");
    private static final Employee RESTAURANT_EMPLOYEE = new Employee(new EmployeeId("E002"), "Restaurant Test Employee");

    @TempDir
    Path folder;

    private FileEmployeeRepository repositoryIn(Path file) {
        return new FileEmployeeRepository(file, new EmployeeSerializer());
    }

    @Test
    @DisplayName("Returns no employees when the file does not exist yet")
    void returns_no_employees_without_file() {
        assertThat(repositoryIn(folder.resolve("employees.jsonl")).getAll()).isEmpty();
    }

    @Test
    @DisplayName("Keeps employees saved by a previous repository")
    void keeps_employees_between_repositories() {
        Path file = folder.resolve("data").resolve("employees.jsonl");
        repositoryIn(file).save(OFFICE_EMPLOYEE);
        repositoryIn(file).save(RESTAURANT_EMPLOYEE);

        FileEmployeeRepository reopened = repositoryIn(file);

        assertThat(reopened.getAll()).containsExactly(OFFICE_EMPLOYEE, RESTAURANT_EMPLOYEE);
        assertThat(reopened.getById(new EmployeeId("E002"))).contains(RESTAURANT_EMPLOYEE);
        assertThat(reopened.getById(new EmployeeId("E999"))).isEmpty();
    }
}