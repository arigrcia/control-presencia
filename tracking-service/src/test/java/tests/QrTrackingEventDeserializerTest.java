package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.qr.QrTrackingEventDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class QrTrackingEventDeserializerTest {
    private final QrTrackingEventDeserializer deserializer = new QrTrackingEventDeserializer("qr-reader-01");

    @Test
    @DisplayName("Should create a tracking event from QR text")
    void shouldDeserializeEmployeeBuildingAndType() {
        TrackingEvent event = deserializer.deserialize("E001;B01;In");

        assertThat(event.employee()).isEqualTo("E001");
        assertThat(event.building()).isEqualTo("B01");
        assertThat(event.type()).isEqualTo(TrackingEvent.Type.In);
        assertThat(event.ss()).isEqualTo("qr-reader-01");
        assertThat(event.ts()).isNotNull();
    }

    @Test
    @DisplayName("Should reject QR text without employee")
    void shouldRejectQrWithoutEmployee() {
        assertThatThrownBy(() -> deserializer.deserialize(";B01;In"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should reject QR text with missing fields")
    void shouldRejectQrWithMissingFields() {
        assertThatThrownBy(() -> deserializer.deserialize("E001;B01"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}