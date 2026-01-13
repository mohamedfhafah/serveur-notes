package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

class StudentServiceTest {

    private StudentService service;
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private List<Course> courses;
    private List<Teacher> teachers;

    @BeforeEach
    void setUp() {
        studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teachers = new ArrayList<>();
        courses = new ArrayList<>();
        service = new StudentService(studentDAO, courses, teachers);
    }

    @Test
    @DisplayName("findStudent retourne les étudiants correspondant au nom et prénom")
    void findStudent_shouldReturnMatchingStudents() {
        // Given
        StudentDTO student1 = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        StudentDTO student2 = new StudentDTO(0, "Durand", "Marie", List.of(), Map.of());
        studentDAO.create(student1);
        studentDAO.create(student2);

        // When
        List<StudentDTO> result = service.findStudent("Dupont", "Jean");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Dupont");
    }

    @Test
    @DisplayName("findStudent retourne liste vide si aucun match")
    void findStudent_shouldReturnEmptyListWhenNoMatch() {
        // Given
        StudentDTO student = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        studentDAO.create(student);

        // When
        List<StudentDTO> result = service.findStudent("Martin", "Pierre");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getStudentById retourne l'étudiant si existe")
    void getStudentById_shouldReturnStudentWhenExists() {
        // Given
        StudentDTO student = new StudentDTO(0, "Dupont", "Jean", List.of(), Map.of());
        int id = studentDAO.create(student);

        // When
        Optional<StudentDTO> result = service.getStudentById(id);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Dupont");
    }

    @Test
    @DisplayName("getStudentById retourne empty si n'existe pas")
    void getStudentById_shouldReturnEmptyWhenNotExists() {
        // When
        Optional<StudentDTO> result = service.getStudentById(999);

        // Then
        assertThat(result).isEmpty();
    }
}
