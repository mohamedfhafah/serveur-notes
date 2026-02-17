package fr.univ_amu.fr.formation.m1info.gla;

import fr.univ_amu.fr.formation.m1info.gla.config.ConfigurationManager;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Application entry point. Delegates wiring to {@link AppBootstrap}.
 */
public class Main {
    private static final int DEFAULT_PORT = 8080;

    /**
     * Boots the application and starts the Javalin server.
     *
     * @param args command-line arguments (supports --port or --port=XXXX)
     */
    public static void main(String... args) {
        int port = resolvePort(args);
        try {
            new AppBootstrap().start(port);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to start application on port " + port, e);
        }
    }

    static int resolvePort(String... args) {
        Optional<String> argPort = getPortFromArgs(args);
        if (argPort.isPresent()) {
            return parsePort(argPort.get(), "command-line argument");
        }

        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            return parsePort(envPort, "PORT environment variable");
        }

        String configPort = ConfigurationManager.getProperty("server_port");
        if (configPort != null && !configPort.isBlank()) {
            return parsePort(configPort, "configuration property server_port");
        }

        return DEFAULT_PORT;
    }

    private static Optional<String> getPortFromArgs(String... args) {
        if (args == null || args.length == 0) {
            return Optional.empty();
        }

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg == null || arg.isBlank()) {
                continue;
            }

            if (arg.startsWith("--port=")) {
                return Optional.of(arg.substring("--port=".length()));
            }
            if ("--port".equals(arg) && i + 1 < args.length) {
                return Optional.ofNullable(args[i + 1]);
            }
        }
        return Optional.empty();
    }

    private static int parsePort(String rawPort, String source) {
        try {
            int port = Integer.parseInt(rawPort.trim());
            if (port < 1 || port > 65_535) {
                throw new IllegalArgumentException("Invalid port from " + source + ": " + port + " (expected 1..65535)");
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid port from " + source + ": " + rawPort, e);
        }
    }
}
