package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcCourseDAOTest {
    private static DataSourceProvider dataSourceProvider;
    private JdbcCourseDAO courseDAO;
    private JdbcTeacherDAO teacherDAO;
    private static final String DB_URL = "jdbc:h2:mem:testdb_course;DB_CLOSE_DELAY=-1";
    private static Flyway flyway;

    @BeforeAll
    static void setUpClass() {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver H2 non trouvé dans le classpath", e);
        }

        flyway = Flyway.configure()
                .dataSource(DB_URL, "sa", "")
                .cleanDisabled(false)
                .load();
    }

    @BeforeEach
    void setUp() {
        dataSourceProvider = new TestDataSourceProvider(DB_URL, "sa", "");
        flyway.clean();
        flyway.migrate();

        courseDAO = new JdbcCourseDAO(dataSourceProvider);
        teacherDAO = new JdbcTeacherDAO(dataSourceProvider);
    }

    @Test
    void testCreate_Algorithme() throws SQLException {
        CourseDTO course = new CourseDTO(null, "Algorithme", "Cours d'algorithmique avancée", 6, "CC+Examen", null);

        Integer id = courseDAO.create(course);

        assertNotNull(id);
        assertTrue(id > 0);
    }

    @Test
    void testCreate_POC_WithTeacher() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Dupont", "Jean");
        Integer teacherId = teacherDAO.create(teacher);
        CourseDTO course = new CourseDTO(null, "POC", "Programmation Orientée Composant", 8, "Projet+Soutenance", teacherId);
        Integer courseId = courseDAO.create(course);
        assertNotNull(courseId);
        assertTrue(courseId > 0);
    }

    @Test
    void testGet_GLA() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Martin", "Sophie");
        Integer teacherId = teacherDAO.create(teacher);
        CourseDTO course = new CourseDTO(null, "Génie logiciel avancé", "Méthodologies et pratiques avancées", 8, "Projet+TP+Examen", teacherId);
        Integer courseId = courseDAO.create(course);
        Optional<CourseDTO> result = courseDAO.get(courseId);
        assertTrue(result.isPresent());
        assertEquals("Génie logiciel avancé", result.get().name());
        assertEquals("Méthodologies et pratiques avancées", result.get().description());
        assertEquals(8, result.get().credits());
        assertEquals("Projet+TP+Examen", result.get().formula());
        assertEquals(teacherId, result.get().supervisorId());
        assertEquals(0L, result.get().version());
    }

    @Test
    void testGet_WhenCourseDoesNotExist() {
        Optional<CourseDTO> result = courseDAO.get(99999);
        assertFalse(result.isPresent());
    }

    @Test
    void testGetAll_M1Courses() throws SQLException {
        int initialCount = courseDAO.getAll().size();
        TeacherDTO teacher1 = new TeacherDTO(null, "Durand", "Pierre");
        TeacherDTO teacher2 = new TeacherDTO(null, "Bernard", "Marie");
        Integer teacherId1 = teacherDAO.create(teacher1);
        Integer teacherId2 = teacherDAO.create(teacher2);
        courseDAO.create(new CourseDTO(null, "Algorithme", "Algorithmique avancée", 6, "CC+Examen", teacherId1));
        courseDAO.create(new CourseDTO(null, "POC", "Programmation Orientée Composant", 8, "Projet", teacherId1));
        courseDAO.create(new CourseDTO(null, "Génie logiciel avancé", "GLA", 8, "Projet+Examen", teacherId2));
        courseDAO.create(new CourseDTO(null, "Anglais", "Anglais scientifique", 3, "Oral", null));
        courseDAO.create(new CourseDTO(null, "Analyse de données", "Big Data et Machine Learning", 7, "TP+Projet", teacherId2));
        courseDAO.create(new CourseDTO(null, "Probabilité", "Probabilités et statistiques", 5, "CC+Examen", null));
        List<CourseDTO> courses = courseDAO.getAll();
        assertEquals(initialCount + 6, courses.size());
    }

    @Test
    void testUpdate_AnalyseDonnees() throws SQLException {
        TeacherDTO teacher1 = new TeacherDTO(null, "Moreau", "Alice");
        Integer teacherId1 = teacherDAO.create(teacher1);
        CourseDTO course = new CourseDTO(null, "Analyse de données", "Introduction au Big Data", 6, "TP", teacherId1);
        Integer courseId = courseDAO.create(course);
        TeacherDTO teacher2 = new TeacherDTO(null, "Laurent", "Thomas");
        Integer teacherId2 = teacherDAO.create(teacher2);
        CourseDTO updatedCourse = new CourseDTO(courseId, "Analyse de données", "Big Data et Machine Learning avancé", 7, "TP+Projet", teacherId2);
        courseDAO.update(updatedCourse);
        Optional<CourseDTO> result = courseDAO.get(courseId);
        assertTrue(result.isPresent());
        assertEquals("Analyse de données", result.get().name());
        assertEquals("Big Data et Machine Learning avancé", result.get().description());
        assertEquals(7, result.get().credits());
        assertEquals("TP+Projet", result.get().formula());
        assertEquals(teacherId2, result.get().supervisorId());
    }

    @Test
    void testUpdate_Probabilite_AddTeacher() throws SQLException {
        CourseDTO course = new CourseDTO(null, "Probabilité", "Théorie des probabilités", 5, "CC+Examen", null);
        Integer courseId = courseDAO.create(course);
        TeacherDTO teacher = new TeacherDTO(null, "Petit", "Julie");
        Integer teacherId = teacherDAO.create(teacher);
        CourseDTO updatedCourse = new CourseDTO(courseId, "Probabilité", "Théorie des probabilités", 5, "CC+Examen", teacherId);
        courseDAO.update(updatedCourse);
        Optional<CourseDTO> result = courseDAO.get(courseId);
        assertTrue(result.isPresent());
        assertEquals(teacherId, result.get().supervisorId());
    }

    @Test
    void testUpdate_WhenCourseDoesNotExist() {
        CourseDTO course = new CourseDTO(99999, "Anglais", "Description", 3, "Oral", null);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseDAO.update(course);
        });
        assertTrue(exception.getMessage().contains("cours introuvable") ||
                exception.getMessage().contains("Update failed"));
    }

    @Test
    void testDelete_GLA() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Girard", "Émilie");
        Integer teacherId = teacherDAO.create(teacher);
        CourseDTO course = new CourseDTO(null, "Génie logiciel avancé", "Méthodologies agiles", 8, "Projet", teacherId);
        Integer courseId = courseDAO.create(course);
        CourseDTO courseToDelete = new CourseDTO(courseId, "Génie logiciel avancé", "Méthodologies agiles", 8, "Projet", teacherId);
        courseDAO.delete(courseToDelete);
        Optional<CourseDTO> result = courseDAO.get(courseId);
        assertFalse(result.isPresent());
    }

    @Test
    void testDelete_WhenCourseDoesNotExist() {
        CourseDTO course = new CourseDTO(99999, "Probabilité", "Description", 5, "CC", null);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            courseDAO.delete(course);
        });
        assertTrue(exception.getMessage().contains("course not found") ||
                exception.getMessage().contains("Delete Error"));
    }

    @Test
    void testCreate_WithNonExistentTeacher() {
        CourseDTO course = new CourseDTO(null, "POC", "Description", 8, "Projet", 99999);
        assertThrows(SQLException.class, () -> {
            courseDAO.create(course);
        });
    }

    @Test
    void testUpdate_ShouldIncrementVersion() throws SQLException {
        Integer courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));
        CourseDTO current = courseDAO.get(courseId).orElseThrow();

        courseDAO.update(new CourseDTO(courseId, "GLA2", "Desc2", 7, "CC", null, current.version()));

        CourseDTO updated = courseDAO.get(courseId).orElseThrow();
        assertEquals(current.version() + 1, updated.version());
    }

    @Test
    void testUpdate_ShouldThrowOptimisticConflictWhenVersionIsStale() throws SQLException {
        Integer courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));
        CourseDTO current = courseDAO.get(courseId).orElseThrow();
        courseDAO.update(new CourseDTO(courseId, "GLA2", "Desc2", 7, "CC", null, current.version()));
        CourseDTO stalePayload = new CourseDTO(courseId, "Again", "Again", 8, "TP", null, current.version());

        assertThrows(OptimisticLockConflictException.class, () -> courseDAO.update(stalePayload));
    }

    @Test
    void testDelete_ShouldThrowOptimisticConflictWhenVersionIsStale() throws SQLException {
        Integer courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));
        CourseDTO current = courseDAO.get(courseId).orElseThrow();
        courseDAO.update(new CourseDTO(courseId, "GLA2", "Desc2", 7, "CC", null, current.version()));
        CourseDTO stalePayload = new CourseDTO(courseId, "GLA2", "Desc2", 7, "CC", null, current.version());

        assertThrows(OptimisticLockConflictException.class, () -> courseDAO.delete(stalePayload));
    }


}
