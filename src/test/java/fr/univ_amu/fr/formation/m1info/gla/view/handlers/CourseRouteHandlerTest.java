package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Route-level tests for {@link CourseRouteHandler}.
 */
class CourseRouteHandlerTest {

    private final AppController controller = Mockito.mock(AppController.class);
    private final CourseRouteHandler handler = new CourseRouteHandler();

    /**
     * Ensures route registration wires the expected endpoints.
     */
    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);
        handler.registerRoutes(app, controller);

        verify(app).post(eq("/course/find"), any());
        verify(app).get(eq("/course/show"), any());
        verify(app).post(eq("/course/savemarks"), any());
    }

    /**
     * Ensures course show route loads students and grade names for the view model.
     */
    @Test
    void getCourseShow_shouldLoadStudentsAndGradeNames() {
        CourseDTO course = new CourseDTO(1, "Java", "Intro", 6, "ET", 0);
        when(controller.getCourseById(1)).thenReturn(Optional.of(course));
        when(controller.getStudentsByCourse(1)).thenReturn(List.of());
        when(controller.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET"));

        Javalin app = Javalin.create(config ->
                config.fileRenderer((path, model, ctx) -> "")
        );
        handler.registerRoutes(app, controller);

        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/course/show?id=1");
            assertThat(response.code()).isEqualTo(200);
        });

        verify(controller).getCourseById(1);
        verify(controller).getStudentsByCourse(1);
        verify(controller).getGradeNamesFromFormula(course);
    }
}
