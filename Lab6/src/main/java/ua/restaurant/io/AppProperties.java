package ua.restaurant.io;

import java.nio.file.Path;
import java.util.Properties;

public final class AppProperties {
    private final Properties properties;
    public AppProperties(Properties properties) { this.properties = properties; }
    public Path path(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing property: " + key);
        }
        return Path.of(value);
    }
}
