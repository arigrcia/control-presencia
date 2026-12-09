package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PostgresJustificationRepository implements JustificationRepository {
    private static final String INSERT = "INSERT INTO justifications (employee, date, reason) VALUES (?, ?, ?)";
    private static final String SELECT_BY_EMPLOYEE = "SELECT employee, date, reason FROM justifications WHERE employee = ? ORDER BY date";
    private final DataSource dataSource;

    public PostgresJustificationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Justification justification) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, justification.employee().value());
            statement.setObject(2, justification.date());
            statement.setString(3, justification.reason());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save justification of " + justification.employee().value(), e);
        }
    }

    @Override
    public List<Justification> getByEmployee(EmployeeId employee) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMPLOYEE)) {
            statement.setString(1, employee.value());
            List<Justification> justifications = new ArrayList<>();
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) justifications.add(new Justification(
                        new EmployeeId(resultSet.getString("employee")),
                        resultSet.getObject("date", LocalDate.class),
                        resultSet.getString("reason")));
            }
            return List.copyOf(justifications);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read justifications of " + employee.value(), e);
        }
    }
}