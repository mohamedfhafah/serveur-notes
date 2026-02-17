package fr.univ_amu.fr.formation.m1info.gla;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provides;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.WebView;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.Response;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class AppBootstrapWiringIntegrationTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Test
    void appBootstrap_shouldWireWebAndApiRoutesTogether() throws SQLException {
        BootstrapTestModule testModule = new BootstrapTestModule();
        Injector injector = Guice.createInjector(testModule);

        AppBootstrap appBootstrap = new AppBootstrap(injector);
        appBootstrap.start(0);
        assertThat(appBootstrap).isNotNull();

        JavalinTest.test(testModule.webView.getApp(), (server, client) -> {
            try (Response homeResponse = client.get("/")) {
                assertThat(homeResponse.code()).isEqualTo(200);
                assertThat(homeResponse.body().string()).contains("AMU Notes");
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

    private static class BootstrapTestModule extends AbstractModule {

        private final BootstrapWebView webView = new BootstrapWebView();
        private final DAO<Integer, TeacherDTO> teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        private final DAO<Integer, CourseDTO> courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        private final DAO<Integer, StudentDTO> studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        @Override
        protected void configure() {
            bind(WebView.class).toInstance(webView);
        }

        @Provides
        @Named("teacherDAO")
        DAO<Integer, TeacherDTO> provideTeacherDAO() {
            return teacherDAO;
        }

        @Provides
        @Named("courseDAO")
        DAO<Integer, CourseDTO> provideCourseDAO() {
            return courseDAO;
        }

        @Provides
        @Named("studentDAO")
        DAO<Integer, StudentDTO> provideStudentDAO() {
            return studentDAO;
        }

        @Provides
        AppController provideAppController(@Named("teacherDAO") DAO<Integer, TeacherDTO> providedTeacherDAO,
                                           @Named("courseDAO") DAO<Integer, CourseDTO> providedCourseDAO,
                                           @Named("studentDAO") DAO<Integer, StudentDTO> providedStudentDAO) {
            TeacherService teacherService = new TeacherService(providedTeacherDAO);
            CourseService courseService = new CourseService(providedCourseDAO);
            StudentService studentService = new StudentService(providedStudentDAO, providedCourseDAO, providedTeacherDAO);

            return new ConcreteAppController(
                    new StudentFacadeImpl(studentService),
                    new CourseFacadeImpl(courseService, studentService),
                    new TeacherFacadeImpl(teacherService));
        }
    }

    private static class BootstrapWebView implements WebView {
        private final Javalin app;
        private final List<RouteHandler> routeHandlers = new ArrayList<>();
        private final Set<RouteHandler> registeredHandlers = new HashSet<>();
        private AppController controller;

        private BootstrapWebView() {
            app = Javalin.create(config -> config.fileRenderer((path, model, ctx) -> "<html><body>AMU Notes</body></html>"));
        }

        @Override
        public void start(int port) {
            // Intentionally no-op for JavalinTest lifecycle.
        }

        @Override
        public void stop() {
            app.stop();
        }

        @Override
        public void registerRouteHandler(RouteHandler routeHandler) {
            routeHandlers.add(routeHandler);
            if (controller != null && registeredHandlers.add(routeHandler)) {
                routeHandler.registerRoutes(app, controller);
            }
        }

        @Override
        public void setController(AppController controller) {
            this.controller = controller;
            for (RouteHandler routeHandler : routeHandlers) {
                if (registeredHandlers.add(routeHandler)) {
                    routeHandler.registerRoutes(app, controller);
                }
            }
        }

        private Javalin getApp() {
            return app;
        }
    }
}
