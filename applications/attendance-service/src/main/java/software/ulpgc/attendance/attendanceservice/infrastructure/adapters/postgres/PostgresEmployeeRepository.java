package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import software.ulpgc.attendance.attendanceservice.architecture.model.Employee;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class PostgresEmployeeRepository implements EmployeeRepository {
    private static final String INSERT = "INSERT INTO employees (id, name) VALUES (?, ?) ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name";
    private static final String SELECT_BY_ID = "SELECT id, name FROM employees WHERE id = ?";
    private final DataSource dataSource;

    public PostgresEmployeeRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Employee employee) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, employee.id().value());
            statement.setString(2, employee.name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save employee " + employee.id().value(), e);
        }
    }

    @Override
    public Optional<Employee> getById(EmployeeId id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setString(1, id.value());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return Optional.empty();
                return Optional.of(new Employee(new EmployeeId(resultSet.getString("id")), resultSet.getString("name")));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read employee " + id.value(), e);
        }
    }
}