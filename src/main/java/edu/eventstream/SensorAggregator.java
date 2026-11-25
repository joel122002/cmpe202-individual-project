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
            List<BigDecimal> exact = readings.stream().map(BigDecimal::valueOf).toList();
            BigDecimal sum = exact.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal average = sum.divide(BigDecimal.valueOf(readings.size()), java.math.MathContext.DECIMAL128);
            BigDecimal variance = exact.stream()
                    .map(v -> v.subtract(average).pow(2))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(readings.size()), java.math.MathContext.DECIMAL128);
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("count", readings.size());
            stats.put("minimum", number(sorted.get(0)));
            stats.put("median", number(sorted.size() % 2 == 1 ? sorted.get(sorted.size() / 2) : (sorted.get(sorted.size() / 2 - 1) + sorted.get(sorted.size() / 2)) / 2));
            stats.put("average", number(average));
            stats.put("maximum", number(sorted.get(sorted.size() - 1)));
            stats.put("std_dev", number(variance.sqrt(java.math.MathContext.DECIMAL128)));
            result.put(sensor, stats);
        });
        return result;
    }

    static Number number(double value) {
        return number(BigDecimal.valueOf(value));
    }

    static Number number(BigDecimal value) {
        BigDecimal rounded = value.setScale(1, RoundingMode.HALF_UP).stripTrailingZeros();
        if (rounded.scale() <= 0) return rounded.longValueExact();
        return rounded.doubleValue();
    }
}
