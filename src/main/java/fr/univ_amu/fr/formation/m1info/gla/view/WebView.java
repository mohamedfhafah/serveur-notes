package fr.univ_amu.fr.formation.m1info.gla.view;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;

/**
 * Interface defining the View layer contract.
 * Manages the web server lifecycle and routing.
 */
public interface WebView {
    /**
     * Starts the web server.
     * 
     * @param port the port to listen on
     */
    void start(int port);

    /**
     * Stops the web server.
     */
    void stop();

    /**
     * Registers a route handler.
     * 
     * @param routeHandler the handler to register
     */
    void registerRouteHandler(RouteHandler routeHandler);

    /**
     * Sets the main application controller.
     * 
     * @param controller the business logic controller
     */
    void setController(AppController controller);
}
