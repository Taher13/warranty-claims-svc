package demo.fleet.warranty.logs;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DiagnosticLogService {

    private final String baseDir;

    public DiagnosticLogService(@Value("${warranty.log-dir}") String baseDir) {
        this.baseDir = baseDir;
    }

    public List<String> list(String vin) {
        Path dir = Paths.get(baseDir, vin);
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public byte[] read(String vin, String name) {
        Path file = Paths.get(baseDir, vin, name);
        if (!file.toString().startsWith(baseDir)) {
            throw new LogAccessDeniedException();
        }
        if (!Files.isRegularFile(file)) {
            throw new LogNotFoundException(name);
        }
        try {
            return Files.readAllBytes(file.normalize());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
