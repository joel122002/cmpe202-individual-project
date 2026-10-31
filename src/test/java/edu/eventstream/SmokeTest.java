package edu.eventstream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
