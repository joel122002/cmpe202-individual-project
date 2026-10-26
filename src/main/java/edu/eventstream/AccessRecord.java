package edu.eventstream;

public record AccessRecord(String user, String door, String result, int durationMs) implements Record { }
