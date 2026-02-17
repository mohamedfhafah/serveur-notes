package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.OptimisticLockConflictException;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StudentControllerApiTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;
    private InMemoryAppControllerApiSupport appController;
    private Javalin app;

    @BeforeEach
    void setUp() {
        studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        int courseId = courseDAO.create(new CourseDTO(null, "GLA", "Genie logiciel", 6, "ET", null));
        studentDAO.create(new StudentDTO(null, "Alice", "Dupont", List.of(courseId), Map.of(
                courseId, Map.of("ET", 14.0)
        )));

        appController = new InMemoryAppControllerApiSupport(teacherDAO, courseDAO, studentDAO);
        app = Javalin.create();
        new StudentController().registerRoutes(app, appController);
    }

    @Test
    void getStudents_shouldReturn200AndStudentsList() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/students")) {
                assertThat(response.code()).isEqualTo(200);

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.isArray()).isTrue();
                assertThat(body).isNotEmpty();
                assertThat(body.get(0).get("name").asText()).isEqualTo("Alice");
                assertThat(body.get(0).get("surname").asText()).isEqualTo("Dupont");
            }
        });
    }

    @Test
    void getStudentById_shouldReturn200WhenStudentExists() {
        int studentId = studentDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/students/" + studentId)) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(studentId);
                assertThat(body.get("name").asText()).isEqualTo("Alice");
            }
        });
    }

    @Test
    void getStudentById_shouldReturn404WhenStudentDoesNotExist() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/students/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void getStudentById_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/students/invalid")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void createStudent_shouldReturn201WhenPayloadIsValid() {
        int existingCourseId = courseDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"Bob\",%n"
                + "  \"surname\": \"Martin\",%n"
                + "  \"courses\": [%d],%n"
                + "  \"marks\": {\"%d\": {\"ET\": 12.5}}%n"
                + "}%n").formatted(existingCourseId, existingCourseId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/students", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(201);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isGreaterThanOrEqualTo(0);
                assertThat(body.get("name").asText()).isEqualTo("Bob");
                assertThat(body.get("surname").asText()).isEqualTo("Martin");
            }
        });

        assertThat(studentDAO.getAll()).hasSize(2);
    }

    @Test
    void createStudent_shouldReturn422WhenCourseDoesNotExist() {
        String json = """
                {
                  "id": null,
                  "name": "Bob",
                  "surname": "Martin",
                  "courses": [9999],
                  "marks": {}
                }
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/students", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @Test
    void createStudent_shouldReturn400WhenPayloadIsMalformed() {
        String malformedJson = "{not-json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/students", malformedJson,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn200WhenPayloadIsValid() {
        int studentId = studentDAO.getAll().get(0).id();
        int existingCourseId = courseDAO.getAll().get(0).id();

        String json = ("{%n"
                + "  \"id\": 222,%n"
                + "  \"name\": \"AliceUpdated\",%n"
                + "  \"surname\": \"DupontUpdated\",%n"
                + "  \"courses\": [%d],%n"
                + "  \"marks\": {\"%d\": {\"ET\": 16.0}}%n"
                + "}%n").formatted(existingCourseId, existingCourseId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/" + studentId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v1\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(studentId);
                assertThat(body.get("name").asText()).isEqualTo("AliceUpdated");
                assertThat(body.get("surname").asText()).isEqualTo("DupontUpdated");
            }
        });

        assertThat(studentDAO.get(studentId)).isPresent();
        StudentDTO updatedStudent = studentDAO.get(studentId).orElseThrow();
        assertThat(updatedStudent.name()).isEqualTo("AliceUpdated");
        assertThat(updatedStudent.surname()).isEqualTo("DupontUpdated");
    }

    @Test
    void updateStudent_shouldReturn404WhenStudentDoesNotExist() {
        int existingCourseId = courseDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"Unknown\",%n"
                + "  \"surname\": \"Student\",%n"
                + "  \"courses\": [%d],%n"
                + "  \"marks\": {}%n"
                + "}%n").formatted(existingCourseId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/999", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn422WhenCourseDoesNotExist() {
        int studentId = studentDAO.getAll().get(0).id();
        String json = """
                {
                  "id": null,
                  "name": "Alice",
                  "surname": "Dupont",
                  "courses": [9999],
                  "marks": {}
                }
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/" + studentId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn400WhenIdIsInvalid() {
        int existingCourseId = courseDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"Alice\",%n"
                + "  \"surname\": \"Dupont\",%n"
                + "  \"courses\": [%d],%n"
                + "  \"marks\": {}%n"
                + "}%n").formatted(existingCourseId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/not-a-number", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn400WhenPayloadIsMalformed() {
        int studentId = studentDAO.getAll().get(0).id();
        String malformedJson = "{bad-json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/" + studentId, malformedJson,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void deleteStudent_shouldReturn204WhenStudentExists() {
        int studentId = studentDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response deleteResponse = client.delete("/api/students/" + studentId, null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(deleteResponse.code()).isEqualTo(204);
            }

            try (Response getResponse = client.get("/api/students/" + studentId)) {
                assertThat(getResponse.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteStudent_shouldReturn404WhenStudentDoesNotExist() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/students/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteStudent_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/students/invalid")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn412WhenIfMatchIsMissing() {
        int studentId = studentDAO.getAll().get(0).id();
        int existingCourseId = courseDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"Alice\",%n"
                + "  \"surname\": \"Dupont\",%n"
                + "  \"courses\": [%d],%n"
                + "  \"marks\": {}%n"
                + "}%n").formatted(existingCourseId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/students/" + studentId, json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(412);
            }
        });
    }

    @Test
    void updateStudent_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getStudentById(1))
                .thenReturn(Optional.of(new StudentDTO(1, "Alice", "Dupont", List.of(), Map.of(), 0L)));
        when(controller.updateStudent(any(StudentDTO.class)))
                .thenThrow(new OptimisticLockConflictException("conflict"));
        Javalin localApp = Javalin.create();
        new StudentController().registerRoutes(localApp, controller);

        String json = """
                {"id": null, "name": "A", "surname": "B", "courses": [], "marks": {}}
                """;
        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.put("/api/students/1", json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }

    @Test
    void deleteStudent_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getStudentById(1))
                .thenReturn(Optional.of(new StudentDTO(1, "Alice", "Dupont", List.of(), Map.of(), 0L)));
        doThrow(new OptimisticLockConflictException("conflict"))
                .when(controller).deleteStudent(1, 0L);
        Javalin localApp = Javalin.create();
        new StudentController().registerRoutes(localApp, controller);

        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.delete("/api/students/1", null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }
}
