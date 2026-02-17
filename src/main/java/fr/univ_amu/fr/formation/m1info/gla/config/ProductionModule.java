package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.data.CourseConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.TeacherConvertor;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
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
import fr.univ_amu.fr.formation.m1info.gla.storage.DataSourceProvider;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcCourseDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcDataSourceProvider;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcStudentDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcTeacherDAO;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
import fr.univ_amu.fr.formation.m1info.gla.view.WebView;

import java.util.List;

/**
 * Guice module for production runtime wiring.
 */
public class ProductionModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(WebView.class).to(ConcreteWebView.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    public DataSourceProvider provideDataSourceProvider() {
        String dbUrl = ConfigurationManager.getProperty("db_url");
        String dbUsername = ConfigurationManager.getProperty("db_username");
        String dbPassword = ConfigurationManager.getProperty("db_password");
        return new JdbcDataSourceProvider(dbUrl, dbUsername, dbPassword);
    }

    @Provides
    @Singleton
    @Named("teacherDAO")
    public DAO<Integer, TeacherDTO> provideTeacherDAO(DataSourceProvider dataSourceProvider) {
        if (useJdbcDao()) {
            return new JdbcTeacherDAO(dataSourceProvider);
        }
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    @Named("courseDAO")
    public DAO<Integer, CourseDTO> provideCourseDAO(DataSourceProvider dataSourceProvider) {
        if (useJdbcDao()) {
            return new JdbcCourseDAO(dataSourceProvider);
        }
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    @Named("studentDAO")
    public DAO<Integer, StudentDTO> provideStudentDAO(DataSourceProvider dataSourceProvider) {
        if (useJdbcDao()) {
            return new JdbcStudentDAO(dataSourceProvider);
        }
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    public List<Teacher> provideTeachers(@Named("teacherDAO") DAO<Integer, TeacherDTO> teacherDAO) {
        TeacherConvertor teacherConvertor = new TeacherConvertor();
        return teacherDAO.getAll().stream()
                .map(teacherConvertor::fromDTO)
                .toList();
    }

    @Provides
    @Singleton
    public List<Course> provideCourses(@Named("courseDAO") DAO<Integer, CourseDTO> courseDAO,
                                       List<Teacher> teachers) {
        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        return courseDAO.getAll().stream()
                .map(courseConvertor::fromDTO)
                .toList();
    }

    @Provides
    @Singleton
    public TeacherService provideTeacherService(@Named("teacherDAO") DAO<Integer, TeacherDTO> teacherDAO) {
        return new TeacherService(teacherDAO);
    }

    @Provides
    @Singleton
    public CourseService provideCourseService(@Named("courseDAO") DAO<Integer, CourseDTO> courseDAO) {
        return new CourseService(courseDAO);
    }

    @Provides
    @Singleton
    public StudentService provideStudentService(@Named("studentDAO") DAO<Integer, StudentDTO> studentDAO,
                                                List<Course> courses,
                                                List<Teacher> teachers) {
        return new StudentService(studentDAO, courses, teachers);
    }

    @Provides
    @Singleton
    public TeacherFacade provideTeacherFacade(TeacherService teacherService) {
        return new TeacherFacadeImpl(teacherService);
    }

    @Provides
    @Singleton
    public CourseFacade provideCourseFacade(CourseService courseService, StudentService studentService) {
        return new CourseFacadeImpl(courseService, studentService);
    }

    @Provides
    @Singleton
    public StudentFacade provideStudentFacade(StudentService studentService) {
        return new StudentFacadeImpl(studentService);
    }

    @Provides
    @Singleton
    public AppController provideAppController(StudentFacade studentFacade,
                                              CourseFacade courseFacade,
                                              TeacherFacade teacherFacade) {
        return new ConcreteAppController(studentFacade, courseFacade, teacherFacade);
    }

    private boolean useJdbcDao() {
        String daoType = ConfigurationManager.getProperty("dao_type");
        return "jdbc".equalsIgnoreCase(daoType);
    }
}
