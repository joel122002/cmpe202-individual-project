package edu.eventstream;

import java.util.Map;
import java.util.Optional;

public final class EventClassifier {
    public Optional<Record> classify(Map<String, String> fields) {
        try {
            if (fields.containsKey("sensor") && fields.containsKey("reading"))
                return Optional.of(new SensorReading(fields.get("sensor"), Double.parseDouble(fields.get("reading"))));
        } catch (NumberFormatException ignored) { }
        try {
            if (fields.containsKey("severity") && fields.containsKey("device"))
                return Optional.of(new DeviceEvent(Severity.valueOf(fields.get("severity")), fields.get("device")));
        } catch (IllegalArgumentException ignored) { }
        return Optional.empty();
    }
}
