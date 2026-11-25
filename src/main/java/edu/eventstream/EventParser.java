package edu.eventstream;

import java.util.LinkedHashMap;
import java.util.Map;

public final class EventParser {
    public Map<String, String> parse(String line) {
        if (line.startsWith("\uFEFF")) line = line.substring(1);
        Map<String, String> fields = new LinkedHashMap<>();
        for (int i = 0; i < line.length();) {
            while (i < line.length() && Character.isWhitespace(line.charAt(i))) i++;
            if (i == line.length()) break;
            int equals = line.indexOf('=', i);
            if (equals <= i) return Map.of();
            String key = line.substring(i, equals);
            i = equals + 1;
            String value;
            if (i < line.length() && line.charAt(i) == '"') {
                int end = line.indexOf('"', i + 1);
                if (end < 0) return Map.of();
                value = line.substring(i + 1, end);
                i = end + 1;
            } else {
                int end = i;
                while (end < line.length() && !Character.isWhitespace(line.charAt(end))) end++;
                value = line.substring(i, end);
                i = end;
            }
            fields.put(key, value);
            while (i < line.length() && Character.isWhitespace(line.charAt(i))) i++;
        }
        return fields;
    }
}
