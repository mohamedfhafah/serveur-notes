package fr.univ_amu.fr.formation.m1info.gla.view;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import io.javalin.Javalin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

class ConcreteWebViewTest {

    private ConcreteWebView webView;
    private AppController controller;
    private RouteHandler routeHandler;

    @BeforeEach
    void setUp() {
        webView = new ConcreteWebView();
        controller = Mockito.mock(AppController.class);
        routeHandler = Mockito.mock(RouteHandler.class);
    }

    @Test
    void registerRouteHandler_shouldRegisterRoutes_whenControllerIsSetLater() {
        // GIVEN
        webView.registerRouteHandler(routeHandler);

        // WHEN
        webView.setController(controller);

        // THEN
        verify(routeHandler, times(1)).registerRoutes(any(Javalin.class), eq(controller));
    }

    @Test
    void registerRouteHandler_shouldRegisterRoutes_whenControllerIsAlreadySet() {
        // GIVEN
        webView.setController(controller);

        // WHEN
        webView.registerRouteHandler(routeHandler);

        // THEN
        verify(routeHandler, times(1)).registerRoutes(any(Javalin.class), eq(controller));
    }
}
