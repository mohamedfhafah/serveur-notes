package fr.univ_amu.fr.formation.m1info.gla;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Names;
import fr.univ_amu.fr.formation.m1info.gla.config.ConfigurationManager;
import fr.univ_amu.fr.formation.m1info.gla.config.ProductionModule;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.DataPopulator;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.WebView;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.CourseController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.StudentController;
import fr.univ_amu.fr.formation.m1info.gla.view.apiHTTP.TeacherController;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.CourseRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.HomeRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.StudentRouteHandler;
import fr.univ_amu.fr.formation.m1info.gla.view.handlers.TeacherRouteHandler;
import org.flywaydb.core.Flyway;

import java.sql.SQLException;

/**
 * Bootstraps the application by assembling dependencies and starting the server.
 */
public class AppBootstrap {

    private static final String DAO_TYPE_JDBC = "jdbc";
    private static final String DAO_TYPE_MEMORY_WITH_INIT = "memoryWithInit";

    private final Injector injector;

    public AppBootstrap() {
        this(Guice.createInjector(new ProductionModule()));
    }

    AppBootstrap(Injector injector) {
        this.injector = injector;
    }

    /**
     * Starts the application on the provided port.
     *
     * @param port server port
     */
    public void start(int port) throws SQLException {
        initializePersistence();

        AppController appController = injector.getInstance(AppController.class);
        WebView webView = injector.getInstance(WebView.class);
        webView.setController(appController);

        registerRouteHandlers(webView);
        webView.start(port);
    }

    private void initializePersistence() throws SQLException {
        String daoType = ConfigurationManager.getProperty("dao_type");
        if (DAO_TYPE_JDBC.equalsIgnoreCase(daoType)) {
            migrateDatabase();
            return;
        }
        if (DAO_TYPE_MEMORY_WITH_INIT.equalsIgnoreCase(daoType)) {
            maybePopulateInMemoryData();
        }
    }

    private void maybePopulateInMemoryData() throws SQLException {
        DAO<Integer, TeacherDTO> teacherDAO = getTeacherDAO();
        DAO<Integer, CourseDTO> courseDAO = getCourseDAO();
        DAO<Integer, StudentDTO> studentDAO = getStudentDAO();

        if (teacherDAO.getAll().isEmpty()
                && courseDAO.getAll().isEmpty()
                && studentDAO.getAll().isEmpty()) {
            new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();
        }
    }

    private void migrateDatabase() {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        ConfigurationManager.getProperty("db_url"),
                        ConfigurationManager.getProperty("db_username"),
                        ConfigurationManager.getProperty("db_password"))
                .load();
        flyway.migrate();
    }

    private void registerRouteHandlers(WebView webView) {
        webView.registerRouteHandler(getRouteHandler(HomeRouteHandler.class));
        webView.registerRouteHandler(getRouteHandler(StudentRouteHandler.class));
        webView.registerRouteHandler(getRouteHandler(CourseRouteHandler.class));
        webView.registerRouteHandler(getRouteHandler(TeacherRouteHandler.class));
        webView.registerRouteHandler(getRouteHandler(TeacherController.class));
        webView.registerRouteHandler(getRouteHandler(StudentController.class));
        webView.registerRouteHandler(getRouteHandler(CourseController.class));
    }

    private <T extends RouteHandler> T getRouteHandler(Class<T> type) {
        return injector.getInstance(type);
    }

    private DAO<Integer, TeacherDTO> getTeacherDAO() {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, TeacherDTO>>() {
                }, Names.named("teacherDAO")));
    }

    private DAO<Integer, CourseDTO> getCourseDAO() {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, CourseDTO>>() {
                }, Names.named("courseDAO")));
    }

    private DAO<Integer, StudentDTO> getStudentDAO() {
        return injector.getInstance(
                Key.get(new TypeLiteral<DAO<Integer, StudentDTO>>() {
                }, Names.named("studentDAO")));
    }
}
