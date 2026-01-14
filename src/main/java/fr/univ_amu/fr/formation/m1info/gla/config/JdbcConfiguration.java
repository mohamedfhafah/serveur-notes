package fr.univ_amu.fr.formation.m1info.gla.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuration class for JDBC connection.
 * Loads database properties and provides a connection.
 */
public class JdbcConfiguration {

    private static final String PROPERTIES_FILE = "configuration.properties";
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = JdbcConfiguration.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new RuntimeException("Sorry, unable to find " + PROPERTIES_FILE);
            }
            properties.load(input);
        } catch (IOException ex) {
            throw new RuntimeException("Error loading configuration properties", ex);
        }
    }

    /**
     * Gets a new database connection based on configured properties.
     * 
     * @return a Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                properties.getProperty("db_url"),
                properties.getProperty("db_username"),
                properties.getProperty("db_password"));
    }

    public static String getDaoType() {
        return properties.getProperty("dao_type");
    }
}
