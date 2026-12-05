package ems.ingestion;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigurationLoader {

    public Properties loadProperties() throws IOException, IOException {

        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Configuration file not found"
                );
            }

            properties.load(input);
        }

        return properties;
    }
}