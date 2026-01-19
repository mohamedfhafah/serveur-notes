package fr.univ_amu.fr.formation.m1info.gla.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConnectionManager {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigurationManager.getProperty("db_url"),
                ConfigurationManager.getProperty("db_username"),
                ConfigurationManager.getProperty("db_password"));
    }
}
