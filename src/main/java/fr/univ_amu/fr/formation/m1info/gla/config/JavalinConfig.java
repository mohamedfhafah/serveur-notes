package fr.univ_amu.fr.formation.m1info.gla.config;

import io.javalin.Javalin;

public class JavalinConfig {
    private final Javalin app;

    public JavalinConfig() {
        this.app = Javalin.create(config -> {
            config.http.defaultContentType = "application/json";
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> {
                    it.anyHost();
                });
            });
        });

        setupRoutes();
    }

    private void setupRoutes() {
        app.get("/", ctx -> ctx.result("Grade Management System API"));
        app.get("/health", ctx -> ctx.json(new HealthResponse("UP")));
    }

    public Javalin getApp() {
        return app;
    }

    private static class HealthResponse {
        private final String status;

        HealthResponse(String status) {
            this.status = status;
        }

        public String getStatus() {
            return status;
        }
    }
}