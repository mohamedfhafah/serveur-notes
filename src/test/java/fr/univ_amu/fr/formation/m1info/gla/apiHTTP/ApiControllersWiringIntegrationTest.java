package fr.univ_amu.fr.formation.m1info.gla.apiHTTP;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.DataPopulator;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.CourseController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.StudentController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.TeacherController;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.HomeRouteHandler;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ApiControllersWiringIntegrationTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void apiRoutesAndWebRoute_shouldCoexistInSameApp() throws Exception {
        var teacherDAO = new InMemoryDAO<Integer, IntegerFactory, TeacherDTO>(new IntegerFactory(-1));
        var courseDAO = new InMemoryDAO<Integer, IntegerFactory, CourseDTO>(new IntegerFactory(-1));
        var studentDAO = new InMemoryDAO<Integer, IntegerFactory, StudentDTO>(new IntegerFactory(-1));

        new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();

        ConcreteWebView webView = new ConcreteWebView();
        AppController mockController = mock(AppController.class);
        webView.setController(mockController);

        var teacherApiController = new TeacherController(teacherDAO);
        var studentApiController = new StudentController(studentDAO, courseDAO);
        var courseApiController = new CourseController(courseDAO, teacherDAO);

        var app = webView.getJavalinApp();
        teacherApiController.registerRoutes(app);
        studentApiController.registerRoutes(app);
        courseApiController.registerRoutes(app);

        webView.registerRouteHandler(new HomeRouteHandler());

        JavalinTest.test(app, (server, client) -> {
            try (Response homeResponse = client.get("/")) {
                assertThat(homeResponse.code()).isEqualTo(200);
                String html = homeResponse.body().string();
                assertThat(html).contains("AMU Notes");
            }

            try (Response teachersResponse = client.get("/api/teachers")) {
                assertThat(teachersResponse.code()).isEqualTo(200);
                JsonNode teachers = OBJECT_MAPPER.readTree(teachersResponse.body().string());
                assertThat(teachers.isArray()).isTrue();
                assertThat(teachers).isNotEmpty();
            }

            try (Response studentsResponse = client.get("/api/students")) {
                assertThat(studentsResponse.code()).isEqualTo(200);
                JsonNode students = OBJECT_MAPPER.readTree(studentsResponse.body().string());
                assertThat(students.isArray()).isTrue();
                assertThat(students).isNotEmpty();
            }

            try (Response coursesResponse = client.get("/api/courses")) {
                assertThat(coursesResponse.code()).isEqualTo(200);
                JsonNode courses = OBJECT_MAPPER.readTree(coursesResponse.body().string());
                assertThat(courses.isArray()).isTrue();
                assertThat(courses).isNotEmpty();
            }
        });
    }
}
