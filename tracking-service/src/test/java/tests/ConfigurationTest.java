package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.infrastructure.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigurationTest {

    @Test
    @DisplayName("Debe leer la dirección y el tópico del broker del fichero de configuración")
    void shouldLoadBrokerUrlAndTopic() {
        Configuration configuration = Configuration.load("configuration.json");

        assertThat(configuration.brokerUrl()).isEqualTo("tcp://localhost:61616");
        assertThat(configuration.brokerTopic()).isEqualTo("attendance.tracking-events");
    }

    @Test
    @DisplayName("Debe leer las direcciones de los servicios de empleados y edificios")
    void shouldLoadServiceUrls() {
        Configuration configuration = Configuration.load("configuration.json");

        assertThat(configuration.employeeServiceUrl()).isEqualTo("http://localhost:8081");
        assertThat(configuration.buildingServiceUrl()).isEqualTo("http://localhost:8082");
    }
}