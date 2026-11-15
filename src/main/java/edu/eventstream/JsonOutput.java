package edu.eventstream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class JsonOutput implements OutputWriter {
    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public void write(Path outdir, Map<String, ?> sensors, Map<String, ?> devices, Map<String, ?> access) throws IOException {
        Files.createDirectories(outdir);
        if (sensors == null) sensors = Map.of();
        if (devices == null) devices = Map.of();
        if (access == null) access = Map.of();
        write(outdir.resolve("sensors.json"), sensors);
        write(outdir.resolve("devices.json"), devices);
        write(outdir.resolve("access.json"), access);
    }

    private void write(Path file, Object value) throws IOException { mapper.writeValue(file.toFile(), value); }
}
