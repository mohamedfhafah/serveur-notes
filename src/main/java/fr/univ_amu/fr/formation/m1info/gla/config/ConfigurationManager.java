package fr.univ_amu.fr.formation.m1info.gla.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigurationManager {
    private static final String PROPERTIES_FILE = "configuration.properties";
    private static final Properties properties = new Properties();

    private ConfigurationManager() {
        throw new UnsupportedOperationException("Utility class");
    }

    static {
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = contextClassLoader.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Sorry, unable to find " + PROPERTIES_FILE);
            }
            properties.load(input);
        } catch (IOException ex) {
            throw new IllegalStateException("Error loading configuration properties", ex);
        }
    }

    public static String getProperty(String key) {
        String systemValue = System.getProperty(key);
        if (systemValue != null) {
            return systemValue;
        }
        return properties.getProperty(key);
    }
}
