package fr.univ_amu.fr.formation.m1info.gla.storage;

import java.sql.Connection;
import java.sql.SQLException;

public interface DataSourceProvider {
    Connection getConnection() throws SQLException;
}
