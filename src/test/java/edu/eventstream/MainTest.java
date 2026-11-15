package edu.eventstream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @Test
    void missingFileReturnsNonZero() {
        assertEquals(1, Main.run(new String[]{"--file", "missing-events.txt"}));
    }
}
