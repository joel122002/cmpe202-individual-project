# Architecture outline

`EventParser` converts one line into key/value fields. `EventClassifier` chooses a record type. The three aggregators own record-specific calculations, and `JsonOutput` serializes their results. `Main` is only the command-line coordinator.
