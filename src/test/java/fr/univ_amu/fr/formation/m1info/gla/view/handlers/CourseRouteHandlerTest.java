package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import io.javalin.Javalin;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CourseRouteHandlerTest {

    private final AppController controller = Mockito.mock(AppController.class);
    private final CourseRouteHandler handler = new CourseRouteHandler();

    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);
        handler.registerRoutes(app, controller);

        verify(app).post(eq("/course/find"), any());
        verify(app).get(eq("/course/show"), any());
        verify(app).post(eq("/course/savemarks"), any());
    }
}
