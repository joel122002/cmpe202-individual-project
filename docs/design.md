# Event Stream Analyzer Design

## Problem statement

The application reads one event record per line, classifies valid sensor readings, device events, and access records, then writes one aggregated JSON document per record type. Invalid records must not stop processing.

## Pattern selection

The classifier boundary acts as a Factory-like selection point: it creates the appropriate immutable record after validating the fields. This keeps parsing separate from domain objects and avoids a large conditional in the CLI.

Each aggregator follows a Strategy-style responsibility: sensor, device, and access calculations are independent implementations behind the orchestration boundary. This is slightly more code than putting all calculations in `Main`, but it keeps tests focused and makes a new record type additive.

## Consequences

The design has small immutable records, focused classes, and easy unit testing. The trade-off is a few more files and the need to update the classifier and output coordinator when registering a new built-in type.

## Extensibility

Network Logs would add `NetworkLog`, `NetworkLogAggregator`, a classifier branch, and output registration without changing existing aggregation logic. JSON Lines input would add a parser implementing the same field-map boundary. CSV output would add another `OutputWriter` implementation; aggregators would remain unchanged.

The matching PlantUML source is in `docs/class-diagram.puml`.
