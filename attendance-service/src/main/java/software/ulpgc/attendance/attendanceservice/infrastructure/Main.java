package software.ulpgc.attendance.attendanceservice.infrastructure;

import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ClockEventPolicy;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListenClockEventsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.RegisterClockEventUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.activemq.ActiveMqEventSubscriber;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonClockEventDeserializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresEmployeeRepository;

import javax.sql.DataSource;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        DataSource dataSource = dataSourceOf(configuration);
        RegisterClockEventUseCase registerClockEvent = new RegisterClockEventUseCase(
                new PostgresEmployeeRepository(dataSource),
                new PostgresClockEventRepository(dataSource),
                new ClockEventPolicy());
        new ListenClockEventsUseCase(
                new ActiveMqEventSubscriber(configuration.brokerUrl(), configuration.brokerTopic(), configuration.clientId()),
                new JsonClockEventDeserializer(configuration.timeZone()),
                registerClockEvent).execute();
    }

    private static DataSource dataSourceOf(Configuration configuration) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(configuration.databaseUrl());
        dataSource.setUser(configuration.databaseUser());
        dataSource.setPassword(configuration.databasePassword());
        return dataSource;
    }
}