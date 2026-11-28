package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.trackingservice.architecture.model.TrackingEvent;
import software.ulpgc.attendance.trackingservice.infrastructure.qr.QrTrackingEventDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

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
}