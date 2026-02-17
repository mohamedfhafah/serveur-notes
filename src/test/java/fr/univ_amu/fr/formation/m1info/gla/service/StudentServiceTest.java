package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

class StudentServiceTest {

    private StudentService service;
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;

    @BeforeEach
    void setUp() {
        studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        service = new StudentService(studentDAO, courseDAO, teacherDAO);
    }

    @Test
    @DisplayName("findStudent retourne les étudiants correspondant au nom et prénom")
    void findStudent_shouldReturnMatchingStudents() {
        StudentDTO student1 = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        StudentDTO student2 = new StudentDTO(0, "Durand", "Marie", List.of(), Map.of());
        studentDAO.create(student1);
        studentDAO.create(student2);
        List<StudentDTO> result = service.findStudent("Dupont", "Jean");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Dupont");
    }

    @Test
    @DisplayName("findStudent retourne liste vide si aucun match")
    void findStudent_shouldReturnEmptyListWhenNoMatch() {
        StudentDTO student = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        studentDAO.create(student);
        List<StudentDTO> result = service.findStudent("Martin", "Pierre");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getStudentById retourne l'étudiant si existe")
    void getStudentById_shouldReturnStudentWhenExists() {
        StudentDTO student = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        int id = studentDAO.create(student);
        Optional<StudentDTO> result = service.getStudentById(id);
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Dupont");
    }

    @Test
    @DisplayName("getStudentById retourne empty si n'existe pas")
    void getStudentById_shouldReturnEmptyWhenNotExists() {
        Optional<StudentDTO> result = service.getStudentById(999);
        assertThat(result).isEmpty();
    }

    @Test
    void getAllStudents_shouldReturnAllStudents() {
        studentDAO.create(new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of()));
        studentDAO.create(new StudentDTO(0, "Durand", "Marie", List.of(), Map.of()));

        assertThat(service.getAllStudents()).hasSize(2);
    }

    @Test
    void addStudent_shouldReturnPersistedStudent() {
        StudentDTO created = service.addStudent(new StudentDTO(null, "A", "B", List.of(), Map.of()));

        assertThat(created.id()).isNotNull();
        assertThat(service.getStudentById(created.id())).contains(created);
    }

    @Test
    void addStudent_shouldWrapSqlException() {
        StudentService errorService = new StudentService(
                new CreateFailingStudentDao(),
                new InMemoryDAO<>(new IntegerFactory(-1)),
                new InMemoryDAO<>(new IntegerFactory(-1)));
        StudentDTO input = new StudentDTO(null, "A", "B", List.of(), Map.of());
        assertThatThrownBy(() -> errorService.addStudent(input))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("création");
    }

    @Test
    void deleteStudent_shouldRemoveStudent() {
        int id = studentDAO.create(new StudentDTO(null, "A", "B", List.of(), Map.of()));

        service.deleteStudent(id);

        assertThat(service.getStudentById(id)).isEmpty();
    }

    @Test
    void deleteStudent_shouldFailWhenMissing() {
        assertThatThrownBy(() -> service.deleteStudent(555))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Étudiant non trouvé");
    }

    @Test
    void deleteStudentWithVersion_shouldRemoveStudent() {
        int id = studentDAO.create(new StudentDTO(null, "A", "B", List.of(), Map.of()));

        service.deleteStudent(id, 0L);

        assertThat(service.getStudentById(id)).isEmpty();
    }

    @Test
    void getStudentsByCourse_shouldReturnOnlyEnrolledStudents() {
        studentDAO.create(new StudentDTO(null, "A", "One", List.of(1), Map.of()));
        studentDAO.create(new StudentDTO(null, "B", "Two", List.of(2), Map.of()));

        List<StudentDTO> enrolled = service.getStudentsByCourse(1);

        assertThat(enrolled).hasSize(1);
        assertThat(enrolled.get(0).name()).isEqualTo("A");
    }

    @Test
    void updateStudent_shouldReturnUpdatedStudent() {
        int id = studentDAO.create(new StudentDTO(null, "Old", "Name", List.of(), Map.of()));
        StudentDTO updated = service.updateStudent(new StudentDTO(id, "New", "Name", List.of(), Map.of()));

        assertThat(updated.name()).isEqualTo("New");
    }

    @Test
    void addMarkToStudent_shouldAddGradeToExistingStudent() {
        int teacherId = teacherDAO.create(new TeacherDTO(null, "Prof", "A"));
        int courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", teacherId));
        int studentId = studentDAO.create(new StudentDTO(null, "A", "B", List.of(courseId), Map.of()));

        service.addMarkToStudent(studentId, courseId, "ET", 15.0);

        StudentDTO student = service.getStudentById(studentId).orElseThrow();
        assertThat(student.marks().get(courseId)).containsEntry("ET", 15.0);
    }

    @Test
    void addMarkToStudent_shouldFailWhenCourseDoesNotExist() {
        int studentId = studentDAO.create(new StudentDTO(null, "A", "B", List.of(), Map.of()));

        assertThatThrownBy(() -> service.addMarkToStudent(studentId, 999, "ET", 12.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cours non trouvé");
    }

    @Test
    void addMarkToStudent_shouldFailWhenStudentDoesNotExist() {
        int teacherId = teacherDAO.create(new TeacherDTO(null, "Prof", "A"));
        int courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", teacherId));

        assertThatThrownBy(() -> service.addMarkToStudent(999, courseId, "ET", 12.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Étudiant non trouvé");
    }

    @Test
    void getStudentGradeDTO_shouldComputeGradeFromFormula() {
        int teacherId = teacherDAO.create(new TeacherDTO(null, "Prof", "A"));
        int courseId = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "0.5*ET + 0.5*CC", teacherId));
        StudentDTO student = new StudentDTO(null, "A", "B", List.of(courseId), Map.of(
                courseId, Map.of("ET", 16.0, "CC", 12.0)
        ));
        int studentId = studentDAO.create(student);

        var grade = service.getStudentGradeDTO(studentDAO.get(studentId).orElseThrow());

        assertThat(grade.grades()).isNotEmpty();
    }

    private static final class CreateFailingStudentDao implements DAO<Integer, StudentDTO> {
        @Override
        public Optional<StudentDTO> get(Integer id) {
            return Optional.empty();
        }

        @Override
        public List<StudentDTO> getAll() {
            return List.of();
        }

        @Override
        public Integer create(StudentDTO object) throws SQLException {
            throw new SQLException("boom");
        }

        @Override
        public void update(StudentDTO object) {
            // no-op
        }

        @Override
        public void delete(StudentDTO object) {
            // no-op
        }
    }
}
