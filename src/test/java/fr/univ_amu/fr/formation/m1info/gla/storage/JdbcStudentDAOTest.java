package fr.univ_amu.fr.formation.m1info.gla.storage;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JdbcStudentDAOTest {

    private JdbcStudentDAO studentDAO;
    private DataSourceProvider dataSourceProvider;
    private static final String DB_URL = "jdbc:h2:mem:testdb_student;DB_CLOSE_DELAY=-1";


    @BeforeEach
    void setUp() {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver H2 non trouvé dans le classpath", e);
        }

        String url = DB_URL;
        Flyway flyway = Flyway.configure()
                .dataSource(url, "sa", "")
                .cleanDisabled(false)
                .load();
        flyway.clean();
        flyway.migrate();
        dataSourceProvider = new TestDataSourceProvider(DB_URL, "sa", "");


        studentDAO = new JdbcStudentDAO(dataSourceProvider);
    }

    private int createTeacherAndCourse(String courseName) throws SQLException {
        try (Connection conn = dataSourceProvider.getConnection()) {
            int teacherId;
            try (PreparedStatement teacherStatement = conn.prepareStatement(
                    "INSERT INTO Teacher (name, surname) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                teacherStatement.setString(1, "Jean");
                teacherStatement.setString(2, "Dupont");
                teacherStatement.executeUpdate();
                try (ResultSet generatedKeys = teacherStatement.getGeneratedKeys()) {
                    teacherId = generatedKeys.next() ? generatedKeys.getInt(1) : -1;
                }
            }

            try (PreparedStatement courseStatement = conn.prepareStatement(
                    "INSERT INTO Course (name, description, credits, formula, teacher_id) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                courseStatement.setString(1, courseName);
                courseStatement.setString(2, "Cours de M1");
                courseStatement.setInt(3, 6);
                courseStatement.setString(4, "AVG");
                courseStatement.setInt(5, teacherId);
                courseStatement.executeUpdate();

                try (ResultSet generatedKeys = courseStatement.getGeneratedKeys()) {
                    return generatedKeys.next() ? generatedKeys.getInt(1) : -1;
                }
            }
        }
    }

    @Test
    void shouldCreateAndRetrieveStudent() throws SQLException {
        int courseId = createTeacherAndCourse("Java");
        Map<Integer, Map<String, Double>> marks = new HashMap<>();
        marks.put(courseId, Map.of("Partiel", 15.5));
        StudentDTO newStudent = new StudentDTO(-1, "Alice", "Wonderland", List.of(courseId), marks);
        Integer id = studentDAO.create(newStudent);
        assertTrue(id > 0);
        Optional<StudentDTO> retrieved = studentDAO.get(id);
        assertTrue(retrieved.isPresent());
        assertEquals("Alice", retrieved.get().name());
        assertEquals(15.5, retrieved.get().marks().get(courseId).get("Partiel"));
        assertEquals(List.of(courseId), retrieved.get().courses());
        assertEquals(0L, retrieved.get().version());
    }

    @Test
    void shouldUpdateStudentName() throws SQLException {
        StudentDTO student = new StudentDTO(-1, "Bob", "Marley", List.of(), new HashMap<>());
        Integer id = studentDAO.create(student);
        StudentDTO toUpdate = new StudentDTO(id, "Robert", "Marley", List.of(), new HashMap<>());
        studentDAO.update(toUpdate);
        Optional<StudentDTO> updated = studentDAO.get(id);
        assertEquals("Robert", updated.get().name());
    }

    @Test
    void shouldDeleteStudentAndCascadeMarks() throws SQLException {
        int courseId = createTeacherAndCourse("Math");
        Map<Integer, Map<String, Double>> marks = new HashMap<>();
        marks.put(courseId, Map.of("TP", 12.0));
        StudentDTO student = new StudentDTO(-1, "John", "Doe", List.of(courseId), marks);
        Integer id = studentDAO.create(student);
        studentDAO.delete(new StudentDTO(id, "John", "Doe", List.of(), new HashMap<>()));
        assertFalse(studentDAO.get(id).isPresent());
    }

    @Test
    void shouldPersistCourseEnrollmentWhenNoMarksAreProvided() throws SQLException {
        int courseId = createTeacherAndCourse("Reseaux");

        StudentDTO student = new StudentDTO(-1, "Nora", "NoMarks", List.of(courseId), Map.of());
        Integer id = studentDAO.create(student);

        Optional<StudentDTO> retrieved = studentDAO.get(id);
        assertTrue(retrieved.isPresent());
        assertEquals(List.of(courseId), retrieved.get().courses());
        assertTrue(retrieved.get().marks().isEmpty());
    }

    @Test
    void shouldReplaceStudentEnrollmentsOnUpdateEvenWithoutMarks() throws SQLException {
        int firstCourseId = createTeacherAndCourse("Algo");
        int secondCourseId = createTeacherAndCourse("BDD");

        StudentDTO created = new StudentDTO(-1, "Milo", "Update", List.of(firstCourseId), Map.of());
        Integer id = studentDAO.create(created);

        StudentDTO updated = new StudentDTO(id, "Milo", "Update", List.of(secondCourseId), Map.of());
        studentDAO.update(updated);

        Optional<StudentDTO> retrieved = studentDAO.get(id);
        assertTrue(retrieved.isPresent());
        assertEquals(List.of(secondCourseId), retrieved.get().courses());
        assertTrue(retrieved.get().marks().isEmpty());
    }

    @Test
    void shouldDeleteStudentWhenIdMatchesEvenIfPayloadDiffers() throws SQLException {
        StudentDTO student = new StudentDTO(-1, "Charlie", "Brown", List.of(), new HashMap<>());
        Integer id = studentDAO.create(student);
        StudentDTO wrongDto = new StudentDTO(id, "WrongName", "Brown", List.of(), new HashMap<>());
        assertDoesNotThrow(() -> studentDAO.delete(wrongDto));
        assertFalse(studentDAO.get(id).isPresent());
    }

    @Test
    void shouldIncrementVersionOnUpdate() throws SQLException {
        Integer id = studentDAO.create(new StudentDTO(-1, "Bob", "Marley", List.of(), new HashMap<>()));
        StudentDTO current = studentDAO.get(id).orElseThrow();

        studentDAO.update(new StudentDTO(id, "Robert", "Marley", List.of(), new HashMap<>(), current.version()));

        StudentDTO updated = studentDAO.get(id).orElseThrow();
        assertEquals(current.version() + 1, updated.version());
    }

    @Test
    void shouldThrowConflictOnUpdateWhenVersionIsStale() throws SQLException {
        Integer id = studentDAO.create(new StudentDTO(-1, "Bob", "Marley", List.of(), new HashMap<>()));
        StudentDTO current = studentDAO.get(id).orElseThrow();
        studentDAO.update(new StudentDTO(id, "Robert", "Marley", List.of(), new HashMap<>(), current.version()));
        StudentDTO stalePayload = new StudentDTO(id, "Again", "Again", List.of(), new HashMap<>(), current.version());

        assertThrows(OptimisticLockConflictException.class, () -> studentDAO.update(stalePayload));
    }

    @Test
    void shouldThrowConflictOnDeleteWhenVersionIsStale() throws SQLException {
        Integer id = studentDAO.create(new StudentDTO(-1, "Bob", "Marley", List.of(), new HashMap<>()));
        StudentDTO current = studentDAO.get(id).orElseThrow();
        studentDAO.update(new StudentDTO(id, "Robert", "Marley", List.of(), new HashMap<>(), current.version()));
        StudentDTO stalePayload = new StudentDTO(id, "Robert", "Marley", List.of(), new HashMap<>(), current.version());

        assertThrows(OptimisticLockConflictException.class, () -> studentDAO.delete(stalePayload));
    }
}
