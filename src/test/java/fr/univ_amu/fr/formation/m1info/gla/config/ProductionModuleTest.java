package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ProductionModuleTest {

    private static final String DAO_TYPE_KEY = "dao_type";

    private final String originalDaoTypeOverride = System.getProperty(DAO_TYPE_KEY);
    private final ProductionModule module = new ProductionModule();

    @AfterEach
    void restoreDaoTypeOverride() {
        if (originalDaoTypeOverride == null) {
            System.clearProperty(DAO_TYPE_KEY);
        } else {
            System.setProperty(DAO_TYPE_KEY, originalDaoTypeOverride);
        }
    }

    @Test
    void provideDataSourceProvider_shouldReturnJdbcProvider() {
        DataSourceProvider provider = module.provideDataSourceProvider();

        assertThat(provider).isInstanceOf(JdbcDataSourceProvider.class);
    }

    @Test
    void provideTeacherDao_shouldReturnInMemoryWhenDaoTypeIsNotJdbc() {
        System.setProperty(DAO_TYPE_KEY, "memoryWithInit");

        DAO<Integer, TeacherDTO> teacherDAO = module.provideTeacherDAO(mock(DataSourceProvider.class));

        assertThat(teacherDAO).isInstanceOf(InMemoryDAO.class);
    }

    @Test
    void provideCourseDao_shouldReturnInMemoryWhenDaoTypeIsNotJdbc() {
        System.setProperty(DAO_TYPE_KEY, "memoryWithInit");

        DAO<Integer, CourseDTO> courseDAO = module.provideCourseDAO(mock(DataSourceProvider.class));

        assertThat(courseDAO).isInstanceOf(InMemoryDAO.class);
    }

    @Test
    void provideStudentDao_shouldReturnInMemoryWhenDaoTypeIsNotJdbc() {
        System.setProperty(DAO_TYPE_KEY, "memoryWithInit");

        DAO<Integer, StudentDTO> studentDAO = module.provideStudentDAO(mock(DataSourceProvider.class));

        assertThat(studentDAO).isInstanceOf(InMemoryDAO.class);
    }

    @Test
    void provideTeacherDao_shouldReturnJdbcWhenDaoTypeIsJdbc() {
        System.setProperty(DAO_TYPE_KEY, "jdbc");

        DAO<Integer, TeacherDTO> teacherDAO = module.provideTeacherDAO(mock(DataSourceProvider.class));

        assertThat(teacherDAO).isInstanceOf(JdbcTeacherDAO.class);
    }

    @Test
    void provideCourseDao_shouldReturnJdbcWhenDaoTypeIsJdbc() {
        System.setProperty(DAO_TYPE_KEY, "jdbc");

        DAO<Integer, CourseDTO> courseDAO = module.provideCourseDAO(mock(DataSourceProvider.class));

        assertThat(courseDAO).isInstanceOf(JdbcCourseDAO.class);
    }

    @Test
    void provideStudentDao_shouldReturnJdbcWhenDaoTypeIsJdbc() {
        System.setProperty(DAO_TYPE_KEY, "jdbc");

        DAO<Integer, StudentDTO> studentDAO = module.provideStudentDAO(mock(DataSourceProvider.class));

        assertThat(studentDAO).isInstanceOf(JdbcStudentDAO.class);
    }

    @Test
    void provideTeacherService_shouldReturnService() {
        TeacherService service = module.provideTeacherService(new InMemoryDAO<>(new IntegerFactory(-1)));

        assertThat(service).isNotNull();
    }

    @Test
    void provideCourseService_shouldReturnService() {
        CourseService service = module.provideCourseService(new InMemoryDAO<>(new IntegerFactory(-1)));

        assertThat(service).isNotNull();
    }

    @Test
    void provideStudentService_shouldReturnService() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        StudentService service = module.provideStudentService(studentDAO, courseDAO, teacherDAO);

        assertThat(service).isNotNull();
    }

    @Test
    void provideTeacherFacade_shouldReturnFacade() {
        TeacherFacade facade = module.provideTeacherFacade(new TeacherService(new InMemoryDAO<>(new IntegerFactory(-1))));

        assertThat(facade).isNotNull();
    }

    @Test
    void provideCourseFacade_shouldReturnFacade() {
        InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        StudentService studentService = module.provideStudentService(studentDAO, courseDAO, teacherDAO);
        CourseFacade facade = module.provideCourseFacade(module.provideCourseService(courseDAO), studentService);

        assertThat(facade).isNotNull();
    }

    @Test
    void provideStudentFacade_shouldReturnFacade() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        StudentService studentService = module.provideStudentService(studentDAO, courseDAO, teacherDAO);

        StudentFacade facade = module.provideStudentFacade(studentService);

        assertThat(facade).isNotNull();
    }

    @Test
    void provideAppController_shouldReturnConcreteController() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        TeacherService teacherService = module.provideTeacherService(teacherDAO);
        CourseService courseService = module.provideCourseService(courseDAO);
        StudentService studentService = module.provideStudentService(studentDAO, courseDAO, teacherDAO);

        TeacherFacade teacherFacade = module.provideTeacherFacade(teacherService);
        CourseFacade courseFacade = module.provideCourseFacade(courseService, studentService);
        StudentFacade studentFacade = module.provideStudentFacade(studentService);

        AppController appController = module.provideAppController(studentFacade, courseFacade, teacherFacade);

        assertThat(appController).isInstanceOf(ConcreteAppController.class);
    }
}
