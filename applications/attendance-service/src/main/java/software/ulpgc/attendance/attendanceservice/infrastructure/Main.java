package software.ulpgc.attendance.attendanceservice.infrastructure;

import org.postgresql.ds.PGSimpleDataSource;
import software.ulpgc.attendance.attendanceservice.architecture.domain.AttendanceEvaluator;
import software.ulpgc.attendance.attendanceservice.architecture.domain.ClockEventPolicy;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.EmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.architecture.ports.out.JustificationRepository;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AddJustificationUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluateDayUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.EvaluatePeriodUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListClockEventsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListEmployeeSchedulesUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListJustificationsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListenClockEventsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.ListenEmployeeEventsUseCase;
import software.ulpgc.attendance.attendanceservice.architecture.usecases.RegisterClockEventUseCase;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.activemq.ActiveMqEventSubscriber;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ClockEventSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.DailyEvaluationSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonClockEventDeserializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JsonEmployeeDeserializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JustificationSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.ScheduleSerializer;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresClockEventRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresEmployeeRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresEmployeeScheduleRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.postgres.PostgresJustificationRepository;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark.AttendanceApi;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.spark.HttpStatusMapper;

import javax.sql.DataSource;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        DataSource dataSource = dataSourceOf(configuration);
        EmployeeRepository employees = new PostgresEmployeeRepository(dataSource);
        PostgresClockEventRepository clockEvents = new PostgresClockEventRepository(dataSource);
        EmployeeScheduleRepository employeeSchedules = new PostgresEmployeeScheduleRepository(dataSource, new ScheduleSerializer());
        JustificationRepository justifications = new PostgresJustificationRepository(dataSource);
        JsonClockEventDeserializer clockEventDeserializer = new JsonClockEventDeserializer(configuration.timeZone());
        RegisterClockEventUseCase registerClockEvent = new RegisterClockEventUseCase(employees, clockEvents, new ClockEventPolicy());
        EvaluateDayUseCase evaluateDay = new EvaluateDayUseCase(employees, employeeSchedules, clockEvents, justifications,
                new AttendanceEvaluator(configuration.tolerance(), configuration.holidays()));
        new ListenClockEventsUseCase(
                new ActiveMqEventSubscriber(configuration.brokerUrl(), configuration.brokerTopic(), configuration.clientId()),
                clockEventDeserializer,
                registerClockEvent).execute();
        new ListenEmployeeEventsUseCase(
                new ActiveMqEventSubscriber(configuration.brokerUrl(), configuration.employeeTopic(), configuration.employeeClientId()),
                new JsonEmployeeDeserializer(),
                employees).execute();
        new AttendanceApi(configuration.apiPort(),
                registerClockEvent,
                new AssignScheduleUseCase(employees, employeeSchedules),
                new AddJustificationUseCase(employees, justifications),
                evaluateDay,
                new EvaluatePeriodUseCase(evaluateDay),
                new ListClockEventsUseCase(employees, clockEvents),
                new ListEmployeeSchedulesUseCase(employees, employeeSchedules),
                new ListJustificationsUseCase(employees, justifications),
                clockEventDeserializer,
                new ClockEventSerializer(),
                new ScheduleSerializer(),
                new DailyEvaluationSerializer(),
                new JustificationSerializer(),
                new HttpStatusMapper()).start();
    }

    private static DataSource dataSourceOf(Configuration configuration) {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setURL(configuration.databaseUrl());
        dataSource.setUser(configuration.databaseUser());
        dataSource.setPassword(configuration.databasePassword());
        return dataSource;
    }
}