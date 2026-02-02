package fr.univ_amu.fr.formation.m1info.gla;

import java.sql.SQLException;

/**
 * Application entry point. Delegates wiring to {@link AppBootstrap}.
 */
public class Main {

    /**
     * Boots the application and starts the Javalin server.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) throws SQLException {
        new AppBootstrap().start(8080);
    }
}
