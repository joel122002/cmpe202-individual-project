package edu.eventstream;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RegressionTest {
    @Test
    void tabsAndBomAreAccepted() {
        var parser = new EventParser();
        assertEquals("temp", parser.parse("\uFEFFts=1\tsensor=temp\treading=21").get("sensor"));
    }

    @Test
    void emptySensorNameIsRejected() {
        assertTrue(new EventClassifier().classifyLine("ts=1 sensor= reading=1").isEmpty());
    }

    @Test
    void replacementCharacterLinesAreSkipped() {
        assertTrue(new EventClassifier().classifyLine("ts=1 sensor=bad reading=�").isEmpty());
    }

    @Test
    void invalidUtf8DoesNotAbortTheFile() throws Exception {
        Path input = Files.createTempFile("invalid-utf8", ".txt");
        Path output = Files.createTempDirectory("invalid-utf8-output");
        Files.write(input, new byte[]{
                't', 's', '=', '1', ' ', 's', 'e', 'n', 's', 'o', 'r', '=', 'b', 'a', 'd',
                (byte) 0xC3, (byte) 0x28, ' ', 'r', 'e', 'a', 'd', 'i', 'n', 'g', '=', '1', '\n',
                't', 's', '=', '2', ' ', 's', 'e', 'n', 's', 'o', 'r', '=', 'g', 'o', 'o', 'd',
                ' ', 'r', 'e', 'a', 'd', 'i', 'n', 'g', '=', '2', '\n'
        });

        assertEquals(0, EventStreamAnalyzer.run(new String[]{"--file", input.toString(), "--outdir", output.toString()}));
        String sensors = Files.readString(output.resolve("sensors.json"), StandardCharsets.UTF_8);
        assertTrue(sensors.contains("good"));
        assertFalse(sensors.contains("bad"));
    }

    @Test
    void standardDeviationUsesHalfUpRounding() {
        var result = new SensorAggregator().aggregate(List.of(
                new SensorReading("temp", 0.05), new SensorReading("temp", 0.15)));
        assertEquals(0.1, result.get("temp").get("std_dev"));
    }

    @Test
    void wholeNumberOutputHasNoDecimalPoint() throws Exception {
        Path dir = Files.createTempDirectory("whole-number-output");
        new JsonOutput().write(dir, new SensorAggregator().aggregate(List.of(
                new SensorReading("temp", 45))), java.util.Map.of(), java.util.Map.of());
        String sensors = Files.readString(dir.resolve("sensors.json"));
        assertTrue(sensors.contains("\"minimum\" : 45"));
        assertFalse(sensors.contains("45.0"));
    }
}
