package fr.univ_amu.fr.formation.m1info.gla;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import fr.univ_amu.fr.formation.m1info.gla.config.ConfigurationManager;
import fr.univ_amu.fr.formation.m1info.gla.config.ProductionModule;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.DataPopulator;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.TeacherConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.view.WebView;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.CourseController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.StudentController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.TeacherController;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.TeacherRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.CourseRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.HomeRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.StudentRouteHandler;

import java.sql.SQLException;
import java.util.List;

/**
 * Bootstraps the application by assembling dependencies and starting the server.
 */
public class AppBootstrap {

    /**
     * Starts the application on the provided port.
     *
     * @param port server port
     */
    public void start(int port) throws SQLException {
        Injector injector = Guice.createInjector(new ProductionModule());

        DAO<Integer, TeacherDTO> teacherDAO = getTeacherDAO(injector);
        DAO<Integer, CourseDTO> courseDAO = getCourseDAO(injector);
        DAO<Integer, StudentDTO> studentDAO = getStudentDAO(injector);

        maybePopulateInMemoryData(teacherDAO, courseDAO, studentDAO);

        // 2. Converters & Models
        TeacherConvertor teacherConvertor = new TeacherConvertor();
        List<Teacher> teachers = teacherDAO.getAll().stream()
                .map(teacherConvertor::fromDTO).toList();

        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        List<Course> courses = courseDAO.getAll().stream()
                .map(courseConvertor::fromDTO).toList();

        // 3. Services (Refactored 2-arg CourseService)
        CourseService courseService = new CourseService(courseDAO, teachers);
        StudentService studentService = new StudentService(studentDAO, courses, teachers);
        TeacherService teacherService = new TeacherService(teacherDAO);

        // 4. Facades & Controller
        StudentFacade studentFacade = new StudentFacadeImpl(studentService);
        CourseFacade courseFacade = new CourseFacadeImpl(courseService, studentService);
        TeacherFacade teacherFacade = new TeacherFacadeImpl(teacherService);
        AppController appController = new ConcreteAppController(studentFacade, courseFacade, teacherFacade);

        // 5. View (Web Server)
        WebView webView = injector.getInstance(WebView.class);
        webView.setController(appController);

        // 6. Register Routes
        webView.registerRouteHandler(new HomeRouteHandler());
        webView.registerRouteHandler(new StudentRouteHandler());
        webView.registerRouteHandler(new CourseRouteHandler());
        webView.registerRouteHandler(new TeacherRouteHandler());
        webView.registerRouteHandler(new TeacherController());
        webView.registerRouteHandler(new StudentController());
        webView.registerRouteHandler(new CourseController());

        // 7 Start Server
        webView.start(port);
    }

    private void maybePopulateInMemoryData(DAO<Integer, TeacherDTO> teacherDAO,
                                           DAO<Integer, CourseDTO> courseDAO,
                                           DAO<Integer, StudentDTO> studentDAO) throws SQLException {
        String daoType = ConfigurationManager.getProperty("dao_type");
        if ("memoryWithInit".equalsIgnoreCase(daoType)
                && teacherDAO.getAll().isEmpty()
                && courseDAO.getAll().isEmpty()
                && studentDAO.getAll().isEmpty()) {
            new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();
        }
    }

    private DAO<Integer, TeacherDTO> getTeacherDAO(Injector injector) {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, TeacherDTO>>() {
                }, Names.named("teacherDAO")));
    }

    private DAO<Integer, CourseDTO> getCourseDAO(Injector injector) {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, CourseDTO>>() {
                }, Names.named("courseDAO")));
    }

    private DAO<Integer, StudentDTO> getStudentDAO(Injector injector) {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, StudentDTO>>() {
                }, Names.named("studentDAO")));
    }
}
