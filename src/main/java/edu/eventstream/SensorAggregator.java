package edu.eventstream;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SensorAggregator {
    public Map<String, Map<String, Object>> aggregate(List<SensorReading> records) {
        Map<String, List<Double>> values = new LinkedHashMap<>();
        records.forEach(r -> values.computeIfAbsent(r.sensor(), ignored -> new ArrayList<>()).add(r.reading()));
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        values.forEach((sensor, readings) -> {
            List<Double> sorted = readings.stream().sorted().toList();
            double sum = readings.stream().mapToDouble(Double::doubleValue).sum();
            double average = sum / readings.size();
            double variance = readings.stream().mapToDouble(v -> Math.pow(v - average, 2)).average().orElse(0);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", readings.size());
            stats.put("minimum", number(sorted.get(0)));
            stats.put("median", number(sorted.size() % 2 == 1 ? sorted.get(sorted.size() / 2) : (sorted.get(sorted.size() / 2 - 1) + sorted.get(sorted.size() / 2)) / 2));
            stats.put("average", number(average));
            stats.put("maximum", number(sorted.get(sorted.size() - 1)));
            stats.put("std_dev", number(Math.sqrt(variance)));
            result.put(sensor, stats);
        });
        return result;
    }

    static Number number(double value) {
        double rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP).doubleValue();
        if (rounded == 0) rounded = 0;
        return rounded == Math.rint(rounded) ? (long) rounded : rounded;
    }
}
