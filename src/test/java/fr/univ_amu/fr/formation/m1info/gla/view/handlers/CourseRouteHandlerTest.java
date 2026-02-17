package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CourseRouteHandlerTest {

    private final AppController controller = mock(AppController.class);
    private final CourseRouteHandler handler = new CourseRouteHandler();

    @Test
    void registerRoutes_shouldRegisterRoutes() {
        Javalin app = mock(Javalin.class);
        handler.registerRoutes(app, controller);

        verify(app).post(eq("/course/find"), any());
        verify(app).get(eq("/course/show"), any());
        verify(app).post(eq("/course/savemarks"), any());
    }

    @Test
    void findRoute_shouldRender200AndUseEmptyFilterByDefault() {
        when(controller.findCoursesByName("")).thenReturn(List.of());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/course/find")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).findCoursesByName("");
    }

    @Test
    void addRoute_shouldRender200AndLoadTeachers() {
        when(controller.getAllTeachers()).thenReturn(List.of());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/course/add")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).getAllTeachers();
    }

    @Test
    void createRoute_shouldCallControllerAndRedirect() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/create",
                    "name=GLA&description=desc&credits=6&formula=ET&teacherId=5",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).createCourse("GLA", "desc", 6, "ET", 5);
    }

    @Test
    void createRoute_shouldAllowNullTeacherId() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/create",
                    "name=GLA&description=desc&credits=6&formula=ET&teacherId=",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).createCourse("GLA", "desc", 6, "ET", null);
    }

    @Test
    void createRoute_shouldReturn400WhenNameMissing() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/create",
                    "formula=ET",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void createRoute_shouldReturn400WhenTeacherIdInvalid() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/create",
                    "name=GLA&teacherId=abc",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void editRoute_shouldRender200WhenCourseExists() {
        CourseDTO course = new CourseDTO(1, "GLA", "Desc", 6, "ET", null);
        when(controller.getCourseById(1)).thenReturn(Optional.of(course));
        when(controller.getAllTeachers()).thenReturn(List.of(new TeacherDTO(1, "Prof", "A")));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/course/edit?id=1")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });
    }

    @Test
    void editRoute_shouldReturn404WhenCourseMissing() {
        when(controller.getCourseById(1)).thenReturn(Optional.empty());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/course/edit?id=1")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void updateRoute_shouldUseFormDescriptionAndCredits() {
        CourseDTO existing = new CourseDTO(1, "Old", "Desc", 6, "ET", null, 99L);
        when(controller.getCourseById(1)).thenReturn(Optional.of(existing));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/update",
                    "id=1&name=NewName&description=NewDesc&credits=8&formula=CC&teacherId=7&version=4",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).updateCourse(argThat(course ->
                course.id() == 1
                        && "NewName".equals(course.name())
                        && "NewDesc".equals(course.description())
                        && course.credits() == 8
                        && "CC".equals(course.formula())
                        && Integer.valueOf(7).equals(course.supervisorId())
                        && course.version() == 4L));
    }

    @Test
    void updateRoute_shouldReturn400WhenIdInvalid() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/update",
                    "id=abc&name=NewName",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateRoute_shouldReturn400WhenVersionMissing() {
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/update",
                    "id=1&name=NewName&description=NewDesc&credits=8&formula=CC&teacherId=7",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void showRoute_shouldRender200AndLoadGradesAndStudents() {
        CourseDTO course = new CourseDTO(1, "GLA", "Desc", 6, "ET", null);
        when(controller.getCourseById(1)).thenReturn(Optional.of(course));
        when(controller.getStudentsByCourse(1)).thenReturn(List.of());
        when(controller.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET"));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/course/show?id=1")) {
                assertThat(response.code()).isEqualTo(200);
            }
        });

        verify(controller).getStudentsByCourse(1);
        verify(controller).getGradeNamesFromFormula(course);
    }

    @Test
    void saveMarks_shouldUpdateOnlyProvidedMarksAndRedirect() {
        CourseDTO course = new CourseDTO(1, "GLA", "Desc", 6, "ET", null);
        StudentDTO s1 = new StudentDTO(10, "A", "X", List.of(1), Map.of());
        StudentDTO s2 = new StudentDTO(11, "B", "Y", List.of(1), Map.of());
        when(controller.getCourseById(1)).thenReturn(Optional.of(course));
        when(controller.getStudentsByCourse(1)).thenReturn(List.of(s1, s2));
        when(controller.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET", "CC"));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/savemarks",
                    "courseId=1&grade_10_ET=12.5&grade_10_CC=&grade_11_ET=14",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isBetween(200, 399);
            }
        });

        verify(controller).addMarkToStudent(10, 1, "ET", 12.5);
        verify(controller).addMarkToStudent(11, 1, "ET", 14.0);
        verify(controller, never()).addMarkToStudent(eq(10), eq(1), eq("CC"), anyDouble());
    }

    @Test
    void saveMarks_shouldReturn400WhenMarkIsOutOfRange() {
        CourseDTO course = new CourseDTO(1, "GLA", "Desc", 6, "ET", null);
        StudentDTO s1 = new StudentDTO(10, "A", "X", List.of(1), Map.of());
        when(controller.getCourseById(1)).thenReturn(Optional.of(course));
        when(controller.getStudentsByCourse(1)).thenReturn(List.of(s1));
        when(controller.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET"));
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/savemarks",
                    "courseId=1&grade_10_ET=22",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void saveMarks_shouldReturn404WhenCourseMissing() {
        when(controller.getCourseById(1)).thenReturn(Optional.empty());
        Javalin app = newApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post(
                    "/course/savemarks",
                    "courseId=1",
                    request -> request.addHeader("Content-Type", "application/x-www-form-urlencoded"))) {
                assertThat(response.code()).isEqualTo(404);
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
