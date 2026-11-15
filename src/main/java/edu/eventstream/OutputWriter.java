package edu.eventstream;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface OutputWriter {
    void write(Path outdir, Map<String, ?> sensors, Map<String, ?> devices, Map<String, ?> access) throws IOException;
}
