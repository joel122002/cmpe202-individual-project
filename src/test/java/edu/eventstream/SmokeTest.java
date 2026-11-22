package edu.eventstream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.List;
import java.util.Map;

class SmokeTest {
    @Test
    void testInfrastructureRuns() {
        assertTrue(true);
    }

    @Test
    void parserReadsUnquotedPairs() {
        assertTrue(new EventParser().parse("ts=1 sensor=temp reading=21").containsKey("sensor"));
    }

    @Test
    void parserReadsQuotedValues() {
        assertTrue(new EventParser().parse("ts=1 msg=\"Heartbeat OK\"").get("msg").contains(" "));
    }

    @Test
    void malformedQuotedLineIsEmpty() {
        assertTrue(new EventParser().parse("ts=1 msg=\"unfinished").isEmpty());
    }

    @Test
    void sensorAggregationGroupsByName() {
        var result = new SensorAggregator().aggregate(List.of(new SensorReading("temp", 2), new SensorReading("temp", 4)));
        assertTrue(result.get("temp").get("count").equals(2));
    }

    @Test
    void sensorAggregationRoundsDecimalValues() {
        var result = new SensorAggregator().aggregate(List.of(new SensorReading("temp", 1.24)));
        assertTrue(result.get("temp").get("average").equals(1.2));
    }

    @Test
    void deviceAggregationCountsSeverities() {
        var result = new DeviceAggregator().aggregate(List.of(new DeviceEvent(Severity.INFO, "d"), new DeviceEvent(Severity.ERROR, "d")));
        assertTrue(((Map<?, ?>) result.get("by_severity")).get("ERROR").equals(1));
    }

    @Test
    void deviceAggregationPrefersHigherSeverityOnTie() {
        var result = new DeviceAggregator().aggregate(List.of(new DeviceEvent(Severity.INFO, "d"), new DeviceEvent(Severity.ERROR, "d")));
        assertTrue(((Map<?, ?>) ((Map<?, ?>) result.get("by_device")).get("d")).get("most_frequent_severity").equals("ERROR"));
    }

    @Test
    void accessAggregationCountsResults() {
        var result = new AccessAggregator().aggregate(List.of(new AccessRecord("u", "door", "GRANTED", 12)));
        assertTrue(((Map<?, ?>) result.get("door")).get("results").toString().contains("GRANTED=1"));
    }

    @Test
    void nearestRankUsesSortedIndex() {
        assertTrue(AccessAggregator.percentile(List.of(10, 20, 30, 40), .50) == 20);
    }

    @Test
    void accessAggregationFlagsThreeDeniedAttempts() {
        var records = List.of(new AccessRecord("u", "door", "DENIED", 1), new AccessRecord("u", "door", "DENIED", 2), new AccessRecord("u", "door", "DENIED", 3));
        assertTrue(((Map<?, ?>) new AccessAggregator().aggregate(records).get("door")).get("flagged_users").toString().contains("u"));
    }

    @Test
    void percentileAtNinetyNineUsesLastValue() {
        assertTrue(AccessAggregator.percentile(List.of(4, 8, 12), .99) == 12);
    }

    @Test
    void classifierRecognizesSensorAndDevice() {
        var classifier = new EventClassifier();
        assertTrue(classifier.classifyLine("ts=1 sensor=temp reading=2").orElseThrow() instanceof SensorReading);
        assertTrue(classifier.classifyLine("ts=1 severity=INFO device=d").orElseThrow() instanceof DeviceEvent);
    }

    @Test
    void classifierSkipsInvalidRecords() {
        assertTrue(new EventClassifier().classifyLine("ts=1 severity=BOGUS device=d").isEmpty());
    }

    @Test
    void classifierRecognizesAccess() {
        assertTrue(new EventClassifier().classifyLine("ts=1 user=u door=d result=GRANTED duration_ms=4").orElseThrow() instanceof AccessRecord);
    }
}
