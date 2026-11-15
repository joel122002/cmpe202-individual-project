package edu.eventstream;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonOutputTest {
    @Test
    void writesPrettyJson() throws Exception {
        Path dir = Files.createTempDirectory("event-output");
        new JsonOutput().write(dir, Map.of("x", Map.of("count", 1)), Map.of(), Map.of());
        String json = Files.readString(dir.resolve("sensors.json"));
        assertTrue(json.contains("\n  \"x\""));
    }
}
