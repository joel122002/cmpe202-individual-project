package edu.eventstream;

public record DeviceEvent(Severity severity, String device) implements Record { }
