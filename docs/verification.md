# Verification

The project uses Maven with Java 17, Jackson for JSON serialization, and JUnit 5. The final verification command is:

```text
mvn test package
```

The test suite covers parsing, classification, all three aggregators, malformed input, CLI errors, output files, rounding, nearest-rank percentiles, and empty inputs.
