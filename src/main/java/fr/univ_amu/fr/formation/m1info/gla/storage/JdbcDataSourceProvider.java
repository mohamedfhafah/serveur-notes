package fr.univ_amu.fr.formation.m1info.gla.storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC data source provider backed by {@link DriverManager}.
 */
public class JdbcDataSourceProvider implements DataSourceProvider {

    private final String url;
    private final String user;
    private final String password;

    public JdbcDataSourceProvider(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
