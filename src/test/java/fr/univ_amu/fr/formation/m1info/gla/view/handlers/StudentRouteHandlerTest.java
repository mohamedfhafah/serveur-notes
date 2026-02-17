package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StudentRouteHandlerTest {

    private final AppController controller = mock(AppController.class);
    private final StudentRouteHandler handler = new StudentRouteHandler();

    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);

        handler.registerRoutes(app, controller);

        verify(app).post(eq("/student/find"), any());
        verify(app).get(eq("/student/show"), any());
        verify(app).post(eq("/student/update"), any());
    }

    @Test
    void findRoute_shouldRender200AndUseEmptyFiltersByDefault() {
        when(controller.findStudents("", "")).thenReturn(List.of());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/find")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).findStudents("", "");
    }

    @Test
    void addRoute_shouldRender200() {
        when(controller.getAllCourses()).thenReturn(List.of());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/add")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).getAllCourses();
    }

    @Test
    void createRoute_shouldCallControllerAndRedirect() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/create",
                    "name=Ana&surname=Durand",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).createStudent("Ana", "Durand", List.of());
    }

    @Test
    void createRoute_shouldReturn400WhenNameMissing() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/create",
                    "surname=Durand",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void createRoute_shouldReturn400WhenCourseIdIsInvalid() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/create",
                    "name=Ana&surname=Durand&courseIds=abc",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void editRoute_shouldRender200WhenStudentExists() {
        StudentDTO student = new StudentDTO(1, "Ana", "Durand", List.of(), Map.of());
        when(controller.getStudentById(1)).thenReturn(Optional.of(student));
        when(controller.getAllCourses()).thenReturn(List.of(new CourseDTO(1, "GLA", "Desc", 6, "ET", null)));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/edit?id=1")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).getStudentById(1);
        verify(controller).getAllCourses();
    }

    @Test
    void editRoute_shouldReturn400WhenIdIsInvalid() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/edit?id=abc")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void editRoute_shouldReturn404WhenStudentMissing() {
        when(controller.getStudentById(1)).thenReturn(Optional.empty());
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/edit?id=1")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void updateRoute_shouldUseFormCoursesAndExistingMarks() {
        StudentDTO existing = new StudentDTO(1, "Old", "Name", List.of(2), Map.of(2, Map.of("ET", 12.0)), 99L);
        when(controller.getStudentById(1)).thenReturn(Optional.of(existing));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/update",
                    "id=1&name=New&surname=Name&version=5&courseIds=2&courseIds=3",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).updateStudent(argThat(student ->
                student.id() == 1
                        && "New".equals(student.name())
                        && "Name".equals(student.surname())
                        && student.courses().equals(List.of(2, 3))
                        && student.marks().equals(existing.marks())
                        && student.version() == 5L));
    }

    @Test
    void updateRoute_shouldReturn400WhenIdIsInvalid() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/update",
                    "id=bad&name=New&surname=Name",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateRoute_shouldReturn400WhenVersionIsMissing() {
        Javalin app = newApp();
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/student/update",
                    "id=1&name=New&surname=Name",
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
                    "/student/delete",
                    "id=10",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).deleteStudent(10);
    }

    @Test
    void showRoute_shouldRender200AndLoadGrades() {
        StudentDTO student = new StudentDTO(5, "Ana", "Durand", List.of(), Map.of());
        GradeDTO gradeDTO = new GradeDTO(Map.of());
        when(controller.getStudentById(5)).thenReturn(Optional.of(student));
        when(controller.getStudentGrades(student)).thenReturn(gradeDTO);
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/show?id=5")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).getStudentById(5);
        verify(controller).getStudentGrades(student);
    }

    @Test
    void showRoute_shouldReturn404WhenStudentMissing() {
        when(controller.getStudentById(5)).thenReturn(Optional.empty());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/show?id=5")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void showRoute_shouldReturn400WhenIdMissing() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/student/show")) {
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
