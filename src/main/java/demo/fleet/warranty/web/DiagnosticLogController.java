package demo.fleet.warranty.web;

import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import demo.fleet.warranty.logs.DiagnosticLogService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DiagnosticLogController {

    private final DiagnosticLogService logs;

    public DiagnosticLogController(DiagnosticLogService logs) {
        this.logs = logs;
    }

    @GetMapping("/v1/vehicles/{vin}/logs")
    public Map<String, Object> list(@PathVariable String vin) {
        List<String> names = logs.list(vin);
        return Map.of("vin", vin, "logs", names);
    }

    @GetMapping("/v1/vehicles/{vin}/logs/download")
    public ResponseEntity<byte[]> download(@PathVariable String vin, @RequestParam String name) {
        byte[] body = logs.read(vin, name);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(Paths.get(name).getFileName().toString()).build().toString())
                .body(body);
    }
}
