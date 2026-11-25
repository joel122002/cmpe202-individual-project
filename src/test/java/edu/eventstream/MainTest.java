package edu.eventstream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.nio.file.Files;

class MainTest {
    @Test
    void missingFileReturnsNonZero() {
        assertEquals(1, Main.run(new String[]{"--file", "missing-events.txt"}));
    }

    @Test
    void validFileCreatesAllOutputs() throws Exception {
        var input = Files.createTempFile("events", ".txt");
        var output = Files.createTempDirectory("results");
        Files.writeString(input, "ts=1 sensor=temp reading=21\n");
        assertEquals(0, Main.run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        assertTrue(Files.exists(output.resolve("sensors.json")) && Files.exists(output.resolve("devices.json")) && Files.exists(output.resolve("access.json")));
        assertTrue(Files.readString(output.resolve("sensors.json")).contains("temperature" ) || Files.readString(output.resolve("sensors.json")).contains("temp"));
    }

    @Test
    void emptyInputStillCreatesThreeObjects() throws Exception {
        var input = Files.createTempFile("empty-events", ".txt");
        var output = Files.createTempDirectory("empty-results");
        assertEquals(0, Main.run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        assertTrue(Files.readString(output.resolve("access.json")).replaceAll("\\s", "").equals("{}"));
    }
}
