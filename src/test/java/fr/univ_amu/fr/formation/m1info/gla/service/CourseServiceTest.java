package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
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
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private List<Teacher> teachers;

    @BeforeEach
    void setUp() {
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        teachers = new ArrayList<>();
        service = new CourseService(courseDAO, studentDAO, teachers);
    }

    @Test
    @DisplayName("findAllCourses retourne tous les cours")
    void findAllCourses_shouldReturnAllCourses() {
        CourseDTO course1 = new CourseDTO(0, "Java", "Intro", 6, "ET", 0);
        CourseDTO course2 = new CourseDTO(0, "Python", "Avancé", 3, "CC", 0);
        courseDAO.create(course1);
        courseDAO.create(course2);
        List<CourseDTO> result = service.findAllCourses();
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("getCourseById retourne le cours si existe")
    void getCourseById_shouldReturnCourseWhenExists() {
        CourseDTO course = new CourseDTO(0, "Java", "Intro", 6, "ET", 0);
        int id = courseDAO.create(course);
        Optional<CourseDTO> result = service.getCourseById(id);
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Java");
    }

    @Test
    @DisplayName("getCourseById retourne empty si n'existe pas")
    void getCourseById_shouldReturnEmptyWhenNotExists() {
        Optional<CourseDTO> result = service.getCourseById(999);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findCourseByName filtre par nom")
    void findCourseByName_shouldFilterByName() {
        CourseDTO course1 = new CourseDTO(0, "Java Basics", "Intro", 6, "ET", 0);
        CourseDTO course2 = new CourseDTO(0, "Python", "Avancé", 3, "CC", 0);
        courseDAO.create(course1);
        courseDAO.create(course2);
        List<CourseDTO> result = service.findCourseByName("Java");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).contains("Java");
    }
}
