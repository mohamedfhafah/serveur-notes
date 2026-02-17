package fr.univ_amu.fr.formation.m1info.gla.view.apihttp;

import fr.univ_amu.fr.formation.m1info.gla.data.DataPopulator;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.HomeRouteHandler;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ApiControllersWiringIntegrationTest {

    @Test
    void apiRoutesAndWebRoute_shouldCoexistInSameApp() throws Exception {
        var teacherDAO = new InMemoryDAO<Integer, IntegerFactory, TeacherDTO>(new IntegerFactory(-1));
        var courseDAO = new InMemoryDAO<Integer, IntegerFactory, CourseDTO>(new IntegerFactory(-1));
        var studentDAO = new InMemoryDAO<Integer, IntegerFactory, StudentDTO>(new IntegerFactory(-1));

        new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();

        ConcreteWebView webView = new ConcreteWebView();
        var appController = new InMemoryAppControllerApiSupport(teacherDAO, courseDAO, studentDAO);
        webView.setController(appController);

        webView.registerRouteHandler(new TeacherController());
        webView.registerRouteHandler(new StudentController());
        webView.registerRouteHandler(new CourseController());
        webView.registerRouteHandler(new HomeRouteHandler());
        var app = webView.getJavalinApp();

        JavalinTest.test(app, (server, client) -> {
            try (Response homeResponse = client.get("/")) {
                assertThat(homeResponse.code()).isEqualTo(200);
                assertThat(homeResponse.body().string()).contains("AMU Notes");
            }

            try (Response teachersResponse = client.get("/api/teachers")) {
                assertThat(teachersResponse.code()).isEqualTo(200);
            }

            try (Response studentsResponse = client.get("/api/students")) {
                assertThat(studentsResponse.code()).isEqualTo(200);
            }

            try (Response coursesResponse = client.get("/api/courses")) {
                assertThat(coursesResponse.code()).isEqualTo(200);
            }
        });
    }
}
