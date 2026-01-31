package fr.univ_amu.fr.formation.m1info.gla.storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDataSourceProvider implements DataSourceProvider{
    private final String url;
    private final String user;
    private final String password;

    public TestDataSourceProvider(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Connection getConnection() throws SQLException{
        return DriverManager.getConnection(url, user, password);
    }

}
