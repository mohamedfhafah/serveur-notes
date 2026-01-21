package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;

/**
 * Handles the home route.
 */
public class HomeRouteHandler implements RouteHandler {

    @Override
    public void registerRoutes(Javalin app, AppController controller) {
        app.get("/", ctx -> {
            ctx.render("home.jte");
        });
    }
}
