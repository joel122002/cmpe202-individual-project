# Architecture outline

`EventParser` converts one line into key/value fields. `EventClassifier` chooses a record type. The three aggregators own record-specific calculations, and `JsonOutput` serializes their results. `Main` is only the command-line coordinator.

The design favors Strategy-like record aggregators and a simple classifier boundary so a new record can be added without rewriting existing aggregation logic.

Responsibilities:

- parsing: `EventParser`
- classification: `EventClassifier`
- calculations: `SensorAggregator`, `DeviceAggregator`, and `AccessAggregator`
- serialization: `JsonOutput`
- process orchestration: `Main`
