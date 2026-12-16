package tests;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.attendanceservice.architecture.model.EmployeeId;
import software.ulpgc.attendance.attendanceservice.architecture.model.Justification;
import software.ulpgc.attendance.attendanceservice.infrastructure.adapters.json.JustificationSerializer;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JustificationSerializerTest {

    @Test
    @DisplayName("Writes each justification with its date and reason")
    void writes_date_and_reason() {
        Justification justification = new Justification(new EmployeeId("E001"), LocalDate.of(2026, 12, 9), "Medical appointment");

        assertThat(new JustificationSerializer().serialize(List.of(justification)))
                .isEqualTo("[{\"date\":\"2026-12-09\",\"reason\":\"Medical appointment\"}]");
    }

    @Test
    @DisplayName("Writes an empty list when there are no justifications")
    void writes_empty_list() {
        assertThat(new JustificationSerializer().serialize(List.of())).isEqualTo("[]");
    }
}