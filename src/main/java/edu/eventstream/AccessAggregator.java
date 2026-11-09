package edu.eventstream;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AccessAggregator {
    public Map<String, Object> aggregate(List<AccessRecord> records) {
        Map<String, List<AccessRecord>> doors = new LinkedHashMap<>();
        records.forEach(r -> doors.computeIfAbsent(r.door(), ignored -> new ArrayList<>()).add(r));
        Map<String, Object> result = new LinkedHashMap<>();
        doors.forEach((door, values) -> result.put(door, doorResult(values)));
        return result;
    }

    private Map<String, Object> doorResult(List<AccessRecord> values) {
            List<Integer> durations = values.stream().map(AccessRecord::durationMs).sorted().toList();
            Map<String, Object> times = new LinkedHashMap<>();
            times.put("min", durations.get(0));
            times.put("50_percentile", percentile(durations, .50));
            times.put("90_percentile", percentile(durations, .90));
            times.put("99_percentile", percentile(durations, .99));
            times.put("max", durations.get(durations.size() - 1));
            Map<String, Integer> counts = new LinkedHashMap<>();
            counts.put("GRANTED", (int) values.stream().filter(r -> r.result().equals("GRANTED")).count());
            counts.put("DENIED", (int) values.stream().filter(r -> r.result().equals("DENIED")).count());
            Map<String, Integer> denied = new LinkedHashMap<>();
            values.stream().filter(r -> r.result().equals("DENIED")).forEach(r -> denied.merge(r.user(), 1, Integer::sum));
            return Map.of("decision_times", times, "results", counts, "flagged_users", denied.entrySet().stream().filter(e -> e.getValue() >= 3).map(Map.Entry::getKey).sorted(Comparator.naturalOrder()).toList());
    }

    static int percentile(List<Integer> sorted, double p) { return sorted.get((int) Math.ceil(p * sorted.size()) - 1); }
}
