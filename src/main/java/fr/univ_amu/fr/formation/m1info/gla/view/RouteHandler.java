package fr.univ_amu.fr.formation.m1info.gla.view;

import io.javalin.Javalin;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;

/**
 * Interface for delegating route registration logic.
 * Helps splitting routing logic into multiple classes.
 */
public interface RouteHandler {

    /**
     * Registers routes on the given Javalin application.
     * 
     * @param app        the Javalin instance
     * @param controller the business controller
     */
    void registerRoutes(Javalin app, AppController controller);
}
