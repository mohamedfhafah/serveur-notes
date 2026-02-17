package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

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
}
