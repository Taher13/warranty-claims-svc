package demo.fleet.warranty.logs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class DiagnosticLogServiceTest {

    private final DiagnosticLogService service = new DiagnosticLogService("var/logs");

    @Test
    void listsLogsForVehicle() {
        assertThat(service.list("ZZZEV1A27RA000101"))
                .containsExactly("bms.log", "dtc-snapshot.log", "service-visit.log");
    }

    @Test
    void listIsEmptyForUnknownVehicle() {
        assertThat(service.list("ZZZEV1A20RA009999")).isEmpty();
    }

    @Test
    void readsLog() {
        String body = new String(service.read("ZZZEV1A27RA000101", "bms.log"), StandardCharsets.UTF_8);
        assertThat(body).contains("ZZZEV1A27RA000101");
    }

    @Test
    void missingLogIsNotFound() {
        assertThatThrownBy(() -> service.read("ZZZEV1A27RA000101", "nope.log"))
                .isInstanceOf(LogNotFoundException.class);
    }
}
