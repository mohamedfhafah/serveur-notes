package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TeacherRouteHandlerTest {

    private final AppController controller = mock(AppController.class);
    private final TeacherRouteHandler handler = new TeacherRouteHandler();

    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);

        handler.registerRoutes(app, controller);

        verify(app).post(eq("/teacher/find"), any());
        verify(app).get(eq("/teacher/edit"), any());
        verify(app).post(eq("/teacher/delete"), any());
    }

    @Test
    void findRoute_shouldRender200AndUseEmptyFiltersByDefault() {
        when(controller.findTeachers("", "")).thenReturn(List.of());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/teacher/find")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).findTeachers("", "");
    }

    @Test
    void createRoute_shouldCallControllerAndRedirect() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/create",
                    "name=Ana&surname=Durand",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).createTeacher("Ana", "Durand");
    }

    @Test
    void createRoute_shouldReturn400WhenSurnameMissing() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/create",
                    "name=Ana",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void editRoute_shouldRender200WhenTeacherExists() {
        when(controller.getTeacherById(1)).thenReturn(Optional.of(new TeacherDTO(1, "Ana", "Durand")));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/teacher/edit?id=1")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });
    }

    @Test
    void editRoute_shouldReturn404WhenTeacherMissing() {
        when(controller.getTeacherById(1)).thenReturn(Optional.empty());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/teacher/edit?id=1")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void editRoute_shouldReturn400WhenIdInvalid() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/teacher/edit?id=abc")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateRoute_shouldCallControllerAndRedirect() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/update",
                    "id=2&name=Bob&surname=Martin",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).updateTeacher(2, "Bob", "Martin");
    }

    @Test
    void updateRoute_shouldReturn400WhenIdInvalid() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/update",
                    "id=oops&name=Bob&surname=Martin",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void deleteRoute_shouldCallControllerAndRedirect() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/delete",
                    "id=2",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).deleteTeacher(2);
    }

    @Test
    void deleteRoute_shouldReturn400WhenIdMissing() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/teacher/delete",
                    "",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    private Javalin newApp() {
        Javalin app = Javalin.create(config ->
                config.fileRenderer((path, model, ctx) -> "<html>ok</html>"));
        handler.registerRoutes(app, controller);
        return app;
    }
}
