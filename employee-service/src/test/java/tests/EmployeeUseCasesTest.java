package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employeeservice.architecture.domain.DomainException;
import software.ulpgc.attendance.employeeservice.architecture.domain.ErrorCode;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.employeeservice.architecture.usecases.GetEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.ListEmployeesUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.RegisterEmployeeUseCase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class EmployeeUseCasesTest {
    private static final Employee OFFICE_EMPLOYEE = new Employee(new EmployeeId("E001"), "Office Test Employee");
    private final TestEmployeeRepository employees = new TestEmployeeRepository();
    private final List<Employee> published = new ArrayList<>();
    private final RegisterEmployeeUseCase registerEmployee = new RegisterEmployeeUseCase(employees, published::add);

    @Test
    @DisplayName("Registers and publishes a new employee")
    void registers_and_publishes_new_employee() {
        registerEmployee.execute(OFFICE_EMPLOYEE);

        assertThat(employees.getById(OFFICE_EMPLOYEE.id())).contains(OFFICE_EMPLOYEE);
        assertThat(published).containsExactly(OFFICE_EMPLOYEE);
    }

    @Test
    @DisplayName("Rejects a duplicate employee without publishing it again")
    void rejects_duplicate_employee() {
        registerEmployee.execute(OFFICE_EMPLOYEE);

        assertThatThrownBy(() -> registerEmployee.execute(new Employee(new EmployeeId("E001"), "Another Name")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.DuplicateEmployee);
        assertThat(published).hasSize(1);
    }

    @Test
    @DisplayName("Rejects getting an unknown employee")
    void rejects_unknown_employee() {
        assertThatThrownBy(() -> new GetEmployeeUseCase(employees).execute(new EmployeeId("E999")))
                .isInstanceOf(DomainException.class)
                .hasFieldOrPropertyWithValue("code", ErrorCode.EmployeeNotFound);
    }

    @Test
    @DisplayName("Lists employees ordered by id")
    void lists_employees_ordered_by_id() {
        Employee restaurantEmployee = new Employee(new EmployeeId("E002"), "Restaurant Test Employee");
        registerEmployee.execute(restaurantEmployee);
        registerEmployee.execute(OFFICE_EMPLOYEE);

        assertThat(new ListEmployeesUseCase(employees).execute()).containsExactly(OFFICE_EMPLOYEE, restaurantEmployee);
    }

    private static final class TestEmployeeRepository implements EmployeeRepository {
        private final Map<EmployeeId, Employee> employees = new HashMap<>();

        @Override
        public void save(Employee employee) {
            employees.put(employee.id(), employee);
        }

        @Override
        public Optional<Employee> getById(EmployeeId id) {
            return Optional.ofNullable(employees.get(id));
        }

        @Override
        public List<Employee> getAll() {
            return List.copyOf(employees.values());
        }
    }
}