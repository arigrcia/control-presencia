package software.ulpgc.attendance.employeeservice.infrastructure;

import software.ulpgc.attendance.employeeservice.architecture.ports.out.EmployeeRepository;
import software.ulpgc.attendance.employeeservice.architecture.usecases.GetEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.ListEmployeesUseCase;
import software.ulpgc.attendance.employeeservice.architecture.usecases.RegisterEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.activemq.ActiveMqEmployeePublisher;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.file.FileEmployeeRepository;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.json.EmployeeSerializer;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.spark.EmployeeApi;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.spark.HttpStatusMapper;

public final class Main {

    static void main() {
        Configuration configuration = Configuration.load("configuration.json");
        EmployeeSerializer serializer = new EmployeeSerializer();
        EmployeeRepository employees = new FileEmployeeRepository(configuration.dataFile(), serializer);
        new EmployeeApi(configuration.apiPort(),
                new RegisterEmployeeUseCase(employees,
                        new ActiveMqEmployeePublisher(configuration.brokerUrl(), configuration.brokerTopic(), serializer)),
                new GetEmployeeUseCase(employees),
                new ListEmployeesUseCase(employees),
                serializer,
                new HttpStatusMapper()).start();
    }
}