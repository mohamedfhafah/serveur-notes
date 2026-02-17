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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CourseControllerApiTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private InMemoryAppControllerApiSupport appController;
    private Javalin app;

    @BeforeEach
    void setUp() {
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        int teacherId = teacherDAO.create(new TeacherDTO(null, "Lacroix", "Albert"));
        courseDAO.create(new CourseDTO(null, "GLA", "Genie logiciel", 6, "ET", teacherId));

        appController = new InMemoryAppControllerApiSupport(teacherDAO, courseDAO, studentDAO);
        app = Javalin.create();
        new CourseController().registerRoutes(app, appController);
    }

    @Test
    void getCourses_shouldReturn200AndCoursesList() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/courses")) {
                assertThat(response.code()).isEqualTo(200);

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.isArray()).isTrue();
                assertThat(body).isNotEmpty();
                assertThat(body.get(0).get("name").asText()).isEqualTo("GLA");
            }
        });
    }

    @Test
    void getCourseById_shouldReturn200WhenCourseExists() {
        int courseId = courseDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/courses/" + courseId)) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(courseId);
                assertThat(body.get("name").asText()).isEqualTo("GLA");
            }
        });
    }

    @Test
    void getCourseById_shouldReturn404WhenCourseDoesNotExist() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/courses/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void getCourseById_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/courses/not-a-number")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void createCourse_shouldReturn201WhenPayloadIsValid() {
        int existingTeacherId = teacherDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"POC\",%n"
                + "  \"description\": \"Programmation Orientee Composants\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"ET\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/courses", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(201);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isGreaterThanOrEqualTo(0);
                assertThat(body.get("name").asText()).isEqualTo("POC");
                assertThat(body.get("formula").asText()).isEqualTo("ET");
                assertThat(body.get("supervisorId").asInt()).isEqualTo(existingTeacherId);
            }
        });

        assertThat(courseDAO.getAll()).hasSize(2);
    }

    @Test
    void createCourse_shouldReturn422WhenSupervisorDoesNotExist() {
        String json = """
                {
                  "id": null,
                  "name": "POC",
                  "description": "Programmation Orientee Composants",
                  "credits": 6,
                  "formula": "ET",
                  "supervisorId": 9999
                }
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/courses", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @ParameterizedTest
    @MethodSource("invalidFormulaPayloads")
    void createCourse_shouldReturn422WhenFormulaIsInvalid(String formulaJsonValue) {
        int existingTeacherId = teacherDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"POC\",%n"
                + "  \"description\": \"Programmation Orientee Composants\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": %s,%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(formulaJsonValue, existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/courses", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    private static Stream<String> invalidFormulaPayloads() {
        return Stream.of(
                "null",
                "\"   \"",
                "\"ET +\""
        );
    }

    @Test
    void createCourse_shouldReturn400WhenPayloadIsMalformed() {
        String malformedJson = "{broken-json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/courses", malformedJson,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn200WhenPayloadIsValid() {
        int courseId = courseDAO.getAll().get(0).id();
        int existingTeacherId = teacherDAO.getAll().get(0).id();

        String json = ("{%n"
                + "  \"id\": 300,%n"
                + "  \"name\": \"GLA Updated\",%n"
                + "  \"description\": \"Genie logiciel avance\",%n"
                + "  \"credits\": 8,%n"
                + "  \"formula\": \"ET\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v1\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(courseId);
                assertThat(body.get("name").asText()).isEqualTo("GLA Updated");
                assertThat(body.get("credits").asInt()).isEqualTo(8);
            }
        });

        assertThat(courseDAO.get(courseId)).isPresent();
        assertThat(courseDAO.get(courseId).orElseThrow().name()).isEqualTo("GLA Updated");
    }

    @Test
    void updateCourse_shouldReturn404WhenCourseDoesNotExist() {
        int existingTeacherId = teacherDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"Unknown\",%n"
                + "  \"description\": \"Unknown\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"ET\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/999", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn422WhenSupervisorDoesNotExist() {
        int courseId = courseDAO.getAll().get(0).id();
        String json = """
                {
                  "id": null,
                  "name": "GLA",
                  "description": "Genie logiciel",
                  "credits": 6,
                  "formula": "ET",
                  "supervisorId": 9999
                }
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn422WhenFormulaIsBlank() {
        int courseId = courseDAO.getAll().get(0).id();
        int existingTeacherId = teacherDAO.getAll().get(0).id();

        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"GLA\",%n"
                + "  \"description\": \"Genie logiciel\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"  \",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn422WhenFormulaSyntaxIsInvalid() {
        int courseId = courseDAO.getAll().get(0).id();
        int existingTeacherId = teacherDAO.getAll().get(0).id();

        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"GLA\",%n"
                + "  \"description\": \"Genie logiciel\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"ET +\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(422);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn400WhenIdIsInvalid() {
        int existingTeacherId = teacherDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"GLA\",%n"
                + "  \"description\": \"Genie logiciel\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"ET\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/not-a-number", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn400WhenPayloadIsMalformed() {
        int courseId = courseDAO.getAll().get(0).id();
        String malformedJson = "{invalid-json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, malformedJson,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void deleteCourse_shouldReturn204WhenCourseExists() {
        int courseId = courseDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response deleteResponse = client.delete("/api/courses/" + courseId, null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(deleteResponse.code()).isEqualTo(204);
            }

            try (Response getResponse = client.get("/api/courses/" + courseId)) {
                assertThat(getResponse.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteCourse_shouldReturn404WhenCourseDoesNotExist() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/courses/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteCourse_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/courses/not-a-number")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn412WhenIfMatchIsMissing() {
        int courseId = courseDAO.getAll().get(0).id();
        int existingTeacherId = teacherDAO.getAll().get(0).id();
        String json = ("{%n"
                + "  \"id\": null,%n"
                + "  \"name\": \"GLA\",%n"
                + "  \"description\": \"Genie logiciel\",%n"
                + "  \"credits\": 6,%n"
                + "  \"formula\": \"ET\",%n"
                + "  \"supervisorId\": %d%n"
                + "}%n").formatted(existingTeacherId);

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/courses/" + courseId, json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(412);
            }
        });
    }

    @Test
    void updateCourse_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getCourseById(1))
                .thenReturn(Optional.of(new CourseDTO(1, "GLA", "Desc", 6, "ET", null, 0L)));
        when(controller.updateCourse(any(CourseDTO.class)))
                .thenThrow(new OptimisticLockConflictException("conflict"));
        Javalin localApp = Javalin.create();
        new CourseController().registerRoutes(localApp, controller);

        String json = """
                {"id": null, "name": "GLA", "description": "Desc", "credits": 6, "formula": "ET", "supervisorId": null}
                """;
        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.put("/api/courses/1", json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }

    @Test
    void deleteCourse_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getCourseById(1))
                .thenReturn(Optional.of(new CourseDTO(1, "GLA", "Desc", 6, "ET", null, 0L)));
        doThrow(new OptimisticLockConflictException("conflict"))
                .when(controller).deleteCourse(1, 0L);
        Javalin localApp = Javalin.create();
        new CourseController().registerRoutes(localApp, controller);

        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.delete("/api/courses/1", null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }
}
