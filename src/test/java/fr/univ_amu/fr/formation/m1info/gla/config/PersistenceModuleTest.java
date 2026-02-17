package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DataSourceProvider;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcCourseDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcDataSourceProvider;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcStudentDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.JdbcTeacherDAO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class PersistenceModuleTest {

    private static final String DAO_TYPE_KEY = "dao_type";

    private final String originalDaoTypeOverride = System.getProperty(DAO_TYPE_KEY);
    private final PersistenceModule module = new PersistenceModule();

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
}