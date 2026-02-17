package fr.univ_amu.fr.formation.m1info.gla;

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
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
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
        // 1. Storage & Data Setup
        var teacherDAO = new InMemoryDAO<Integer, IntegerFactory, TeacherDTO>(new IntegerFactory(-1));
        var courseDAO = new InMemoryDAO<Integer, IntegerFactory, CourseDTO>(new IntegerFactory(-1));
        var studentDAO = new InMemoryDAO<Integer, IntegerFactory, StudentDTO>(new IntegerFactory(-1));

        new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();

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
        WebView webView = new ConcreteWebView();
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
}
