package edu.eventstream;

import java.util.Map;
import java.util.Optional;

public final class EventClassifier {
    private final EventParser parser = new EventParser();

    public Optional<Record> classifyLine(String line) {
        if (line.indexOf('\uFFFD') >= 0) return Optional.empty();
        return classify(parser.parse(line));
    }

    public Optional<Record> classify(Map<String, String> fields) {
        if (!fields.containsKey("ts")) return Optional.empty();
        try {
            if (fields.containsKey("sensor") && !fields.get("sensor").isBlank() && fields.containsKey("reading")) {
                double reading = Double.parseDouble(fields.get("reading"));
                if (Double.isFinite(reading)) return Optional.of(new SensorReading(fields.get("sensor"), reading));
            }
        } catch (NumberFormatException ignored) { }
        try {
            if (fields.containsKey("severity") && fields.containsKey("device"))
                return Optional.of(new DeviceEvent(Severity.valueOf(fields.get("severity")), fields.get("device")));
        } catch (IllegalArgumentException ignored) { }
        try {
            String result = fields.get("result");
            if (fields.containsKey("user") && fields.containsKey("door") && ("GRANTED".equals(result) || "DENIED".equals(result)))
                return Optional.of(new AccessRecord(fields.get("user"), fields.get("door"), result, Integer.parseInt(fields.get("duration_ms"))));
        } catch (NumberFormatException ignored) { }
        return Optional.empty();
    }
}
