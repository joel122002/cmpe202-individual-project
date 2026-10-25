package edu.eventstream;

import java.util.Map;
import java.util.Optional;

public final class EventClassifier {
    public Optional<Record> classify(Map<String, String> fields) {
        try {
            if (fields.containsKey("sensor") && fields.containsKey("reading"))
                return Optional.of(new SensorReading(fields.get("sensor"), Double.parseDouble(fields.get("reading"))));
        } catch (NumberFormatException ignored) { }
        return Optional.empty();
    }
}
