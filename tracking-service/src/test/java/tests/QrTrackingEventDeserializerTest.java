package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.infrastructure.adapters.qr.QrTrackingEventDeserializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class QrTrackingEventDeserializerTest {

    @Test
    @DisplayName("Debe crear un fichaje a partir del texto del QR")
    void shouldDeserializeEmployeeBuildingAndType() {
        TrackingEvent event = new QrTrackingEventDeserializer().deserialize("E001;B01;In");

        assertThat(event.employee()).isEqualTo("E001");
        assertThat(event.building()).isEqualTo("B01");
        assertThat(event.type()).isEqualTo(TrackingEvent.Type.In);
        assertThat(event.ts()).isNotNull();
    }

    @Test
    @DisplayName("Debe rechazar un QR sin empleado")
    void shouldRejectQrWithoutEmployee() {
        assertThatThrownBy(() -> new QrTrackingEventDeserializer().deserialize(";B01;In"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Debe rechazar un QR al que le faltan campos")
    void shouldRejectQrWithMissingFields() {
        assertThatThrownBy(() -> new QrTrackingEventDeserializer().deserialize("E001;B01"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}