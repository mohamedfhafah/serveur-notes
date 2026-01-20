package fr.univ_amu.fr.formation.m1info.gla.view;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.Main;
import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

import java.net.URI;
import java.nio.file.Path;
import java.util.Objects;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation of WebView using Javalin and JTE.
 */
public class ConcreteWebView implements WebView {

    private Javalin app;
    private AppController controller;
    private final List<RouteHandler> routeHandlers = new ArrayList<>();

    public ConcreteWebView() {
        // Configuration JTE et Javalin
        try {
            // Utilisation du même mécanisme de résolution de template que JavalinConfig
            URI templateDir = Objects.requireNonNull(Main.class.getResource("/templates/")).toURI();
            CodeResolver codeResolver = new DirectoryCodeResolver(Path.of(templateDir));
            TemplateEngine templateEngine = TemplateEngine.create(codeResolver, ContentType.Html);

            this.app = Javalin.create(config -> {
                config.fileRenderer(new JavalinJte(templateEngine));
                config.staticFiles.add("/public", Location.CLASSPATH);
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Javalin/JTE", e);
        }
    }

    @Override
    public void start(int port) {
        if (app != null) {
            app.start(port);
        }
    }

    @Override
    public void stop() {
        if (app != null) {
            app.stop();
        }
    }

    @Override
    public void registerRouteHandler(RouteHandler routeHandler) {
        this.routeHandlers.add(routeHandler);
        if (this.controller != null && this.app != null) {
            routeHandler.registerRoutes(this.app, this.controller);
        }
    }

    @Override
    public void setController(AppController controller) {
        this.controller = controller;
        // Si des handlers sont déjà enregistrés, on peut initialiser leurs routes
        // maintenant si l'app est prête
        if (this.app != null) {
            for (RouteHandler handler : routeHandlers) {
                handler.registerRoutes(this.app, this.controller);
            }
        }
    }

    public Javalin getJavalinApp() {
        return this.app;
    }
}
