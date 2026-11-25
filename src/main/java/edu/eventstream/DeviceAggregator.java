package edu.eventstream;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DeviceAggregator {
    public Map<String, Object> aggregate(List<DeviceEvent> records) {
        if (records.isEmpty()) return Map.of();
        Map<Severity, Integer> severityCounts = new EnumMap<>(Severity.class);
        Map<String, EnumMap<Severity, Integer>> devices = new LinkedHashMap<>();
        for (DeviceEvent record : records) {
            severityCounts.merge(record.severity(), 1, Integer::sum);
            devices.computeIfAbsent(record.device(), ignored -> new EnumMap<>(Severity.class)).merge(record.severity(), 1, Integer::sum);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Integer> bySeverity = new LinkedHashMap<>();
        for (Severity severity : Severity.values()) bySeverity.put(severity.name(), severityCounts.getOrDefault(severity, 0));
        result.put("by_severity", bySeverity);
        Map<String, Object> byDevice = new LinkedHashMap<>();
        devices.forEach((device, counts) -> {
            Severity best = Severity.CRITICAL;
            for (Severity severity : Severity.values()) if (counts.getOrDefault(severity, 0) > counts.getOrDefault(best, 0)) best = severity;
            byDevice.put(device, Map.of("total", counts.values().stream().mapToInt(Integer::intValue).sum(), "most_frequent_severity", best.name()));
        });
        result.put("by_device", byDevice);
        return result;
    }
}
