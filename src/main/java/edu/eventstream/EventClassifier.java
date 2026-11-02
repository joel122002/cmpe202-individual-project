package edu.eventstream;

import java.util.Map;
import java.util.Optional;

public final class EventClassifier {
    private final EventParser parser = new EventParser();

    public Optional<Record> classifyLine(String line) {
        return classify(parser.parse(line));
    }

    public Optional<Record> classify(Map<String, String> fields) {
        try {
            if (fields.containsKey("sensor") && fields.containsKey("reading"))
                return Optional.of(new SensorReading(fields.get("sensor"), Double.parseDouble(fields.get("reading"))));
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
