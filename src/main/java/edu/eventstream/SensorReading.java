package edu.eventstream;

public record SensorReading(String sensor, double reading) implements Record { }
