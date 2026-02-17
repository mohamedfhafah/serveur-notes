package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcTeacherDAOTest {
    private JdbcTeacherDAO teacherDAO;
    private DataSourceProvider dataSourceProvider;
    private static final String DB_URL = "jdbc:h2:mem:testdb_teacher;DB_CLOSE_DELAY=-1";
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
        flyway.clean();
        flyway.migrate();
        dataSourceProvider = new TestDataSourceProvider(DB_URL, "sa", "");

        teacherDAO = new JdbcTeacherDAO(dataSourceProvider);
    }

    @Test
    void testCreate() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Dupont", "Jean");
        Integer id = teacherDAO.create(teacher);
        assertNotNull(id);
        assertTrue(id > 0);
    }

    @Test
    void testGet_WhenTeacherExists() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Martin", "Pierre");
        Integer id = teacherDAO.create(teacher);
        Optional<TeacherDTO> result = teacherDAO.get(id);
        assertTrue(result.isPresent());
        assertEquals("Martin", result.get().name());
        assertEquals("Pierre", result.get().surname());
        assertEquals(id, result.get().id());
        assertEquals(0L, result.get().version());
    }

    @Test
    void testGet_WhenTeacherDoesNotExist() {
        Optional<TeacherDTO> result = teacherDAO.get(99999);
        assertFalse(result.isPresent());
    }

    @Test
    void testGetAll() throws SQLException {
        int initialCount = teacherDAO.getAll().size();
        teacherDAO.create(new TeacherDTO(null, "Dupont", "Jean"));
        teacherDAO.create(new TeacherDTO(null, "Martin", "Marie"));
        teacherDAO.create(new TeacherDTO(null, "Durand", "Paul"));
        List<TeacherDTO> teachers = teacherDAO.getAll();
        assertEquals(initialCount + 3, teachers.size());
    }

    @Test
    void testGetAll_Content() throws SQLException {
        TeacherDTO teacher1 = new TeacherDTO(null, "Dupont", "Jean");
        TeacherDTO teacher2 = new TeacherDTO(null, "Martin", "Marie");
        Integer id1 = teacherDAO.create(teacher1);
        Integer id2 = teacherDAO.create(teacher2);
        List<TeacherDTO> teachers = teacherDAO.getAll();
        assertTrue(teachers.stream().anyMatch(t -> t.id().equals(id1)));
        assertTrue(teachers.stream().anyMatch(t -> t.id().equals(id2)));
    }

    @Test
    void testUpdate_WhenTeacherExists() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Dupont", "Jean");
        Integer id = teacherDAO.create(teacher);
        TeacherDTO updatedTeacher = new TeacherDTO(id, "Durand", "Jacques");
        teacherDAO.update(updatedTeacher);
        Optional<TeacherDTO> result = teacherDAO.get(id);
        assertTrue(result.isPresent());
        assertEquals("Durand", result.get().name());
        assertEquals("Jacques", result.get().surname());
    }

    @Test
    @DisplayName("Test update - enseignant inexistant")
    void testUpdate_WhenTeacherDoesNotExist() {
        TeacherDTO teacher = new TeacherDTO(99999, "Dupont", "Jean");
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            teacherDAO.update(teacher);
        });
        assertTrue(exception.getMessage().contains("Don't find Teacher with id"));
    }

    @Test
    void testDelete_WhenTeacherExists() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Dupont", "Jean");
        Integer id = teacherDAO.create(teacher);
        TeacherDTO teacherToDelete = new TeacherDTO(id, "Dupont", "Jean");
        teacherDAO.delete(teacherToDelete);
        Optional<TeacherDTO> result = teacherDAO.get(id);
        assertFalse(result.isPresent());
    }

    @Test
    void testDelete_WhenTeacherDoesNotExist() {
        TeacherDTO teacher = new TeacherDTO(99999, "Dupont", "Jean");
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            teacherDAO.delete(teacher);
        });
        assertTrue(exception.getMessage().contains("Data does not match any Teacher"));
    }

    @Test
    void testDelete_WhenIdMatchesEvenIfPayloadDiffers() throws SQLException {
        TeacherDTO teacher = new TeacherDTO(null, "Dupont", "Jean");
        Integer id = teacherDAO.create(teacher);
        TeacherDTO wrongTeacher = new TeacherDTO(id, "Martin", "Pierre");
        assertDoesNotThrow(() -> teacherDAO.delete(wrongTeacher));
        assertFalse(teacherDAO.get(id).isPresent());
    }

    @Test
    void testUpdate_ShouldIncrementVersion() throws SQLException {
        Integer id = teacherDAO.create(new TeacherDTO(null, "Dupont", "Jean"));
        TeacherDTO current = teacherDAO.get(id).orElseThrow();

        teacherDAO.update(new TeacherDTO(id, "Dupont2", "Jean2", current.version()));

        TeacherDTO updated = teacherDAO.get(id).orElseThrow();
        assertEquals(current.version() + 1, updated.version());
    }

    @Test
    void testUpdate_ShouldThrowOptimisticConflictWhenVersionIsStale() throws SQLException {
        Integer id = teacherDAO.create(new TeacherDTO(null, "Dupont", "Jean"));
        TeacherDTO current = teacherDAO.get(id).orElseThrow();
        teacherDAO.update(new TeacherDTO(id, "Dupont2", "Jean2", current.version()));
        TeacherDTO stalePayload = new TeacherDTO(id, "Again", "Again", current.version());

        assertThrows(OptimisticLockConflictException.class,
                () -> teacherDAO.update(stalePayload));
    }

    @Test
    void testDelete_ShouldThrowOptimisticConflictWhenVersionIsStale() throws SQLException {
        Integer id = teacherDAO.create(new TeacherDTO(null, "Dupont", "Jean"));
        TeacherDTO current = teacherDAO.get(id).orElseThrow();
        teacherDAO.update(new TeacherDTO(id, "Dupont2", "Jean2", current.version()));
        TeacherDTO stalePayload = new TeacherDTO(id, "Dupont2", "Jean2", current.version());

        assertThrows(OptimisticLockConflictException.class,
                () -> teacherDAO.delete(stalePayload));
    }

    @Test
    void testCreate_WithNullValues() {
        TeacherDTO teacher = new TeacherDTO(null, null, null);
        assertDoesNotThrow(() -> {
            teacherDAO.create(teacher);
        });
    }
}
