# Event Stream Analyzer

Java 17 command-line application for classifying IoT event records and writing aggregated JSON files.

The application keeps parsing, classification, aggregation, and output as separate responsibilities. It is intentionally small: record-specific aggregators consume classified records, while the CLI coordinates file input and output.

Build with `mvn test package`, then run:

```text
java -jar Joel_Varghese_EventStreamAnalyzer.jar --file events.txt --outdir results
```

The `--file` argument is required. `--outdir` defaults to the current directory. The command always writes `sensors.json`, `devices.json`, and `access.json`; empty record types produce `{}`.

Malformed records are skipped. Percentiles use nearest rank; median uses the average of the two middle values for even-sized inputs. Standard deviation is population standard deviation.

The timestamp field is accepted for input completeness and is not used in aggregation. Extra fields are ignored.

Tests: `mvn test`. Package: `mvn package`.

The runnable entry point is `edu.eventstream.EventStreamAnalyzer`; the packaged JAR includes its runtime dependencies.
