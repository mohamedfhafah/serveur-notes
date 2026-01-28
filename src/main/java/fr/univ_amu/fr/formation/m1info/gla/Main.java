package fr.univ_amu.fr.formation.m1info.gla;

/**
 * Application entry point. Delegates wiring to {@link AppBootstrap}.
 */
public class Main {

    /**
     * Boots the application and starts the Javalin server.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        new AppBootstrap().start(8080);
    }
}
