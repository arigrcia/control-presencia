package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import software.ulpgc.attendance.attendanceservice.architecture.model.ClockEvent;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.ClockEventRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class PostgresClockEventRepository implements ClockEventRepository {
    private static final String INSERT = "INSERT INTO clock_events (employee, building, source, time, type) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_EMPLOYEE_AND_DATE =
            "SELECT employee, building, source, time, type FROM clock_events WHERE employee = ? AND time >= ? AND time < ? ORDER BY time";
    private final DataSource dataSource;

    public PostgresClockEventRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(ClockEvent event) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, event.employee().value());
            statement.setString(2, event.building());
            statement.setString(3, event.source());
            statement.setObject(4, event.time());
            statement.setString(5, event.type().name());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save clock event of " + event.employee().value(), e);
        }
    }

    @Override
    public List<ClockEvent> getByEmployeeAndDate(EmployeeId employee, LocalDate date) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMPLOYEE_AND_DATE)) {
            statement.setString(1, employee.value());
            statement.setObject(2, date.atStartOfDay());
            statement.setObject(3, date.plusDays(1).atStartOfDay());
            List<ClockEvent> events = new ArrayList<>();
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) events.add(clockEventOf(resultSet));
            }
            return List.copyOf(events);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read clock events of " + employee.value(), e);
        }
    }

    private static ClockEvent clockEventOf(ResultSet resultSet) throws SQLException {
        return new ClockEvent(
                new EmployeeId(resultSet.getString("employee")),
                resultSet.getString("building"),
                resultSet.getString("source"),
                resultSet.getObject("time", LocalDateTime.class),
                ClockEvent.Type.valueOf(resultSet.getString("type")));
    }
}