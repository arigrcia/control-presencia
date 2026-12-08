package software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres;

import software.ulpgc.attendance.attendanceservice.architecture.model.DateRange;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeSchedule;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ScheduleSerializer;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PostgresEmployeeScheduleRepository implements EmployeeScheduleRepository {
    private static final String INSERT =
            "INSERT INTO employee_schedules (employee, schedule, period_start, period_end) VALUES (?, CAST(? AS jsonb), ?, ?)";
    private static final String SELECT_BY_EMPLOYEE =
            "SELECT employee, schedule, period_start, period_end FROM employee_schedules WHERE employee = ? ORDER BY period_start";
    private final DataSource dataSource;
    private final ScheduleSerializer serializer;

    public PostgresEmployeeScheduleRepository(DataSource dataSource, ScheduleSerializer serializer) {
        this.dataSource = dataSource;
        this.serializer = serializer;
    }

    @Override
    public void save(EmployeeSchedule employeeSchedule) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, employeeSchedule.employee().value());
            statement.setString(2, serializer.serialize(employeeSchedule.schedule()));
            statement.setObject(3, employeeSchedule.period().start());
            statement.setObject(4, employeeSchedule.period().end());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save schedule of " + employeeSchedule.employee().value(), e);
        }
    }

    @Override
    public List<EmployeeSchedule> getByEmployee(EmployeeId employee) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMPLOYEE)) {
            statement.setString(1, employee.value());
            List<EmployeeSchedule> employeeSchedules = new ArrayList<>();
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) employeeSchedules.add(employeeScheduleOf(resultSet));
            }
            return List.copyOf(employeeSchedules);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read schedules of " + employee.value(), e);
        }
    }

    private EmployeeSchedule employeeScheduleOf(ResultSet resultSet) throws SQLException {
        return new EmployeeSchedule(
                new EmployeeId(resultSet.getString("employee")),
                serializer.deserialize(resultSet.getString("schedule")),
                new DateRange(resultSet.getObject("period_start", LocalDate.class), resultSet.getObject("period_end", LocalDate.class)));
    }
}