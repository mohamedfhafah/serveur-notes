package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StudentRouteHandlerTest {

    private final AppController controller = Mockito.mock(AppController.class);
    private final StudentRouteHandler handler = new StudentRouteHandler();

    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);
        handler.registerRoutes(app, controller);

        verify(app).post(eq("/student/find"), any());
        verify(app).get(eq("/student/show"), any());
    }
}
