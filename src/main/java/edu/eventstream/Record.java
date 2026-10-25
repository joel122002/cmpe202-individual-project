package edu.eventstream;

public sealed interface Record permits SensorReading, DeviceEvent, AccessRecord { }
