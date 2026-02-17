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

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TeacherControllerApiTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;
    private InMemoryAppControllerApiSupport appController;
    private Javalin app;

    @BeforeEach
    void setUp() {
        teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        var courseDAO = new InMemoryDAO<Integer, IntegerFactory, CourseDTO>(new IntegerFactory(-1));
        var studentDAO = new InMemoryDAO<Integer, IntegerFactory, StudentDTO>(new IntegerFactory(-1));
        appController = new InMemoryAppControllerApiSupport(teacherDAO, courseDAO, studentDAO);
        teacherDAO.create(new TeacherDTO(null, "Lacroix", "Albert"));

        app = Javalin.create();
        new TeacherController().registerRoutes(app, appController);
    }

    @Test
    void getTeachers_shouldReturn200AndTeachersList() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/teachers")) {
                assertThat(response.code()).isEqualTo(200);

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.isArray()).isTrue();
                assertThat(body).isNotEmpty();
                assertThat(body.get(0).get("name").asText()).isEqualTo("Lacroix");
                assertThat(body.get(0).get("surname").asText()).isEqualTo("Albert");
            }
        });
    }

    @Test
    void getTeacherById_shouldReturn200WhenTeacherExists() {
        int existingId = teacherDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/teachers/" + existingId)) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(existingId);
                assertThat(body.get("name").asText()).isEqualTo("Lacroix");
                assertThat(body.get("surname").asText()).isEqualTo("Albert");
            }
        });
    }

    @Test
    void getTeacherById_shouldReturn404WhenMissing() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/teachers/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void getTeacherById_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.get("/api/teachers/not-a-number")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void createTeacher_shouldReturn201WhenPayloadIsValid() {
        String json = """
                {"id": null, "name": "Martin", "surname": "Sophie"}
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/teachers", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(201);
                assertThat(response.header("ETag")).isEqualTo("\"v0\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isGreaterThanOrEqualTo(0);
                assertThat(body.get("name").asText()).isEqualTo("Martin");
                assertThat(body.get("surname").asText()).isEqualTo("Sophie");
            }
        });

        assertThat(teacherDAO.getAll()).hasSize(2);
    }

    @Test
    void createTeacher_shouldReturn400WhenPayloadIsMalformed() {
        String malformedJson = "{bad json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.post("/api/teachers", malformedJson,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateTeacher_shouldReturn200WhenTeacherExists() {
        int existingId = teacherDAO.getAll().get(0).id();
        String json = """
                {"id": 123, "name": "Updated", "surname": "Teacher"}
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/teachers/" + existingId, json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(200);
                assertThat(response.header("ETag")).isEqualTo("\"v1\"");

                JsonNode body = OBJECT_MAPPER.readTree(response.body().string());
                assertThat(body.get("id").asInt()).isEqualTo(existingId);
                assertThat(body.get("name").asText()).isEqualTo("Updated");
                assertThat(body.get("surname").asText()).isEqualTo("Teacher");
            }
        });

        assertThat(teacherDAO.get(existingId)).isPresent();
        assertThat(teacherDAO.get(existingId).orElseThrow().name()).isEqualTo("Updated");
    }

    @Test
    void updateTeacher_shouldReturn404WhenTeacherDoesNotExist() {
        String json = """
                {"id": null, "name": "Updated", "surname": "Teacher"}
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/teachers/999", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void updateTeacher_shouldReturn400WhenIdIsInvalid() {
        String json = """
                {"id": null, "name": "Updated", "surname": "Teacher"}
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/teachers/NaN", json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateTeacher_shouldReturn400WhenPayloadIsMalformed() {
        int existingId = teacherDAO.getAll().get(0).id();
        String malformedJson = "{broken-json";

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/teachers/" + existingId, malformedJson,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void deleteTeacher_shouldReturn204WhenTeacherExists() {
        int existingId = teacherDAO.getAll().get(0).id();

        JavalinTest.test(app, (server, client) -> {
            try (Response deleteResponse = client.delete("/api/teachers/" + existingId, null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(deleteResponse.code()).isEqualTo(204);
            }

            try (Response getResponse = client.get("/api/teachers/" + existingId)) {
                assertThat(getResponse.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteTeacher_shouldReturn404WhenTeacherDoesNotExist() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/teachers/999")) {
                assertThat(response.code()).isEqualTo(404);
            }
        });
    }

    @Test
    void deleteTeacher_shouldReturn400WhenIdIsInvalid() {
        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.delete("/api/teachers/not-a-number")) {
                assertThat(response.code()).isEqualTo(400);
            }
        });
    }

    @Test
    void updateTeacher_shouldReturn412WhenIfMatchIsMissing() {
        int existingId = teacherDAO.getAll().get(0).id();
        String json = """
                {"id": null, "name": "Updated", "surname": "Teacher"}
                """;

        JavalinTest.test(app, (server, client) -> {
            try (Response response = client.put("/api/teachers/" + existingId, json,
                    request -> request.addHeader("Content-Type", "application/json"))) {
                assertThat(response.code()).isEqualTo(412);
            }
        });
    }

    @Test
    void updateTeacher_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getTeacherById(1)).thenReturn(Optional.of(new TeacherDTO(1, "A", "B", 0L)));
        when(controller.updateTeacher(any(TeacherDTO.class)))
                .thenThrow(new OptimisticLockConflictException("conflict"));
        Javalin localApp = Javalin.create();
        new TeacherController().registerRoutes(localApp, controller);

        String json = """
                {"id": null, "name": "Updated", "surname": "Teacher"}
                """;
        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.put("/api/teachers/1", json,
                    request -> {
                        request.addHeader("Content-Type", "application/json");
                        request.addHeader("If-Match", "\"v0\"");
                    })) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }

    @Test
    void deleteTeacher_shouldReturn409WhenOptimisticLockConflictOccurs() {
        var controller = mock(fr.univ_amu.fr.formation.m1info.gla.controller.AppController.class);
        when(controller.getTeacherById(1)).thenReturn(Optional.of(new TeacherDTO(1, "A", "B", 0L)));
        doThrow(new OptimisticLockConflictException("conflict"))
                .when(controller).deleteTeacher(1, 0L);
        Javalin localApp = Javalin.create();
        new TeacherController().registerRoutes(localApp, controller);

        JavalinTest.test(localApp, (server, client) -> {
            try (Response response = client.delete("/api/teachers/1", null,
                    request -> request.addHeader("If-Match", "\"v0\""))) {
                assertThat(response.code()).isEqualTo(409);
            }
        });
    }
}
