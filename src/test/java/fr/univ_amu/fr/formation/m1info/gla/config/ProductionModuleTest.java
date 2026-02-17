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
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcCourseDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcDataSourceProvider;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcStudentDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcTeacherDAO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@SuppressWarnings({
        "PMD.UnitTestContainsTooManyAsserts",
        "PMD.AvoidAccessibilityAlteration"
})
class ProductionModuleTest {

    private static final String DAO_TYPE_KEY = "dao_type";
    private final String originalDaoType = ConfigurationManager.getProperty(DAO_TYPE_KEY);

    private final ProductionModule module = new ProductionModule();

    @AfterEach
    void restoreProperties() throws Exception {
        setProperty(DAO_TYPE_KEY, originalDaoType);
    }

    @Test
    void provideDataSourceProvider_shouldReturnJdbcProvider() {
        DataSourceProvider provider = module.provideDataSourceProvider();
        assertThat(provider).isInstanceOf(JdbcDataSourceProvider.class);
    }

    @Test
    void provideDaos_shouldReturnInMemoryImplementationsWhenDaoTypeIsNotJdbc() throws Exception {
        setProperty(DAO_TYPE_KEY, "memoryWithInit");
        DataSourceProvider provider = mock(DataSourceProvider.class);

        DAO<Integer, TeacherDTO> teacherDAO = module.provideTeacherDAO(provider);
        DAO<Integer, CourseDTO> courseDAO = module.provideCourseDAO(provider);
        DAO<Integer, StudentDTO> studentDAO = module.provideStudentDAO(provider);

        assertThat(teacherDAO).isInstanceOf(InMemoryDAO.class);
        assertThat(courseDAO).isInstanceOf(InMemoryDAO.class);
        assertThat(studentDAO).isInstanceOf(InMemoryDAO.class);
    }

    @Test
    void provideDaos_shouldReturnJdbcImplementationsWhenDaoTypeIsJdbc() throws Exception {
        setProperty(DAO_TYPE_KEY, "jdbc");
        DataSourceProvider provider = mock(DataSourceProvider.class);

        DAO<Integer, TeacherDTO> teacherDAO = module.provideTeacherDAO(provider);
        DAO<Integer, CourseDTO> courseDAO = module.provideCourseDAO(provider);
        DAO<Integer, StudentDTO> studentDAO = module.provideStudentDAO(provider);

        assertThat(teacherDAO).isInstanceOf(JdbcTeacherDAO.class);
        assertThat(courseDAO).isInstanceOf(JdbcCourseDAO.class);
        assertThat(studentDAO).isInstanceOf(JdbcStudentDAO.class);
    }

    @Test
    void provideServicesAndFacades_shouldAssembleConcreteTypes() {
        @SuppressWarnings("unchecked")
        DAO<Integer, TeacherDTO> teacherDAO = mock(DAO.class);
        @SuppressWarnings("unchecked")
        DAO<Integer, CourseDTO> courseDAO = mock(DAO.class);
        @SuppressWarnings("unchecked")
        DAO<Integer, StudentDTO> studentDAO = mock(DAO.class);

        TeacherService teacherService = module.provideTeacherService(teacherDAO);
        CourseService courseService = module.provideCourseService(courseDAO);
        StudentService studentService = module.provideStudentService(studentDAO, courseDAO, teacherDAO);

        TeacherFacade teacherFacade = module.provideTeacherFacade(teacherService);
        CourseFacade courseFacade = module.provideCourseFacade(courseService, studentService);
        StudentFacade studentFacade = module.provideStudentFacade(studentService);
        AppController appController = module.provideAppController(studentFacade, courseFacade, teacherFacade);

        assertThat(teacherService).isNotNull();
        assertThat(courseService).isNotNull();
        assertThat(studentService).isNotNull();
        assertThat(teacherFacade).isNotNull();
        assertThat(courseFacade).isNotNull();
        assertThat(studentFacade).isNotNull();
        assertThat(appController).isInstanceOf(ConcreteAppController.class);
    }

    private static void setProperty(String key, String value) throws Exception {
        Field propertiesField = ConfigurationManager.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        Properties properties = (Properties) propertiesField.get(null);
        if (value == null) {
            properties.remove(key);
        } else {
            properties.setProperty(key, value);
        }
    }
}
