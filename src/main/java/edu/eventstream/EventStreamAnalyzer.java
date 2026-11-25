package edu.eventstream;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class EventStreamAnalyzer {
    private EventStreamAnalyzer() { }

    public static void main(String[] args) { System.exit(run(args)); }

    static int run(String[] args) {
        try {
            Path file = null, outdir = Path.of(".");
            for (int i = 0; i < args.length; i++) {
                if (args[i].equals("--file") && i + 1 < args.length) file = Path.of(args[++i]);
                else if (args[i].equals("--outdir") && i + 1 < args.length) outdir = Path.of(args[++i]);
                else throw new IllegalArgumentException("Unknown or incomplete argument: " + args[i]);
            }
            if (file == null) throw new IllegalArgumentException("Missing required --file argument");
            if (!Files.isRegularFile(file)) throw new IllegalArgumentException("Input file does not exist: " + file);
            List<SensorReading> sensors = new ArrayList<>();
            List<DeviceEvent> devices = new ArrayList<>();
            List<AccessRecord> access = new ArrayList<>();
            EventClassifier classifier = new EventClassifier();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8
                    .newDecoder().onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE)))) {
                String line;
                while ((line = reader.readLine()) != null) classifier.classifyLine(line).ifPresent(record -> {
                    if (record instanceof SensorReading r) sensors.add(r);
                    else if (record instanceof DeviceEvent r) devices.add(r);
                    else if (record instanceof AccessRecord r) access.add(r);
                });
            }
            new JsonOutput().write(outdir, new SensorAggregator().aggregate(sensors), new DeviceAggregator().aggregate(devices), new AccessAggregator().aggregate(access));
            return 0;
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }
}
