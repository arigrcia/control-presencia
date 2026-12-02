package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.infrastructure.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigurationTest {

    @Test
    @DisplayName("Should load broker url and topic from configuration file")
    void shouldLoadBrokerUrlAndTopic() {
        Configuration configuration = Configuration.load("configuration.json");

        assertThat(configuration.brokerUrl()).isEqualTo("tcp://localhost:61616");
        assertThat(configuration.brokerTopic()).isEqualTo("attendance.tracking-events");
    }

    @Test
    @DisplayName("Should load employee and building service urls")
    void shouldLoadServiceUrls() {
        Configuration configuration = Configuration.load("configuration.json");

        assertThat(configuration.employeeServiceUrl()).isEqualTo("http://localhost:8081");
        assertThat(configuration.buildingServiceUrl()).isEqualTo("http://localhost:8082");
    }
}