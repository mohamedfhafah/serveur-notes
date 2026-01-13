package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.assertj.core.api.Assertions.*;

class CourseServiceTest {

    private CourseService service;
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private List<Teacher> teachers;

    @BeforeEach
    void setUp() {
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teachers = new ArrayList<>();
        service = new CourseService(courseDAO, teachers);
    }

    @Test
    @DisplayName("findAllCourses retourne tous les cours")
    void findAllCourses_shouldReturnAllCourses() {
        // Given
        CourseDTO course1 = new CourseDTO(0, "Java", "Intro", 6, "ET", 0);
        CourseDTO course2 = new CourseDTO(0, "Python", "Avancé", 3, "CC", 0);
        courseDAO.create(course1);
        courseDAO.create(course2);

        // When
        List<CourseDTO> result = service.findAllCourses();

        // Then
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("getCourseById retourne le cours si existe")
    void getCourseById_shouldReturnCourseWhenExists() {
        // Given
        CourseDTO course = new CourseDTO(0, "Java", "Intro", 6, "ET", 0);
        int id = courseDAO.create(course);

        // When
        Optional<CourseDTO> result = service.getCourseById(id);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Java");
    }

    @Test
    @DisplayName("getCourseById retourne empty si n'existe pas")
    void getCourseById_shouldReturnEmptyWhenNotExists() {
        // When
        Optional<CourseDTO> result = service.getCourseById(999);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findCourseByName filtre par nom")
    void findCourseByName_shouldFilterByName() {
        // Given
        CourseDTO course1 = new CourseDTO(0, "Java Basics", "Intro", 6, "ET", 0);
        CourseDTO course2 = new CourseDTO(0, "Python", "Avancé", 3, "CC", 0);
        courseDAO.create(course1);
        courseDAO.create(course2);

        // When
        List<CourseDTO> result = service.findCourseByName("Java");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).contains("Java");
    }
}
