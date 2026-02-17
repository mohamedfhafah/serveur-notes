package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;

class CourseServiceTest {

    private CourseService service;
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;

    @BeforeEach
    void setUp() {
        courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        service = new CourseService(courseDAO);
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

    @Test
    void getGradeNamesFromFormula_shouldReturnVariablesForValidFormula() {
        CourseDTO course = new CourseDTO(0, "Java", "Intro", 6, "0.5*ET + 0.5*CC", 0);

        Set<String> result = service.getGradeNamesFromFormula(course);

        assertThat(result).containsExactlyInAnyOrder("ET", "CC");
    }

    @Test
    void getGradeNamesFromFormula_shouldReturnEmptyForInvalidFormula() {
        CourseDTO course = new CourseDTO(0, "Java", "Intro", 6, null, 0);

        Set<String> result = service.getGradeNamesFromFormula(course);

        assertThat(result).isEmpty();
    }

    @Test
    void addCourse_shouldReturnPersistedCourse() {
        CourseDTO created = service.addCourse(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));

        assertThat(created.id()).isNotNull();
        assertThat(service.getCourseById(created.id())).contains(created);
    }

    @Test
    void addCourse_shouldWrapSqlException() {
        CourseService errorService = new CourseService(new CreateFailingCourseDao());
        CourseDTO input = new CourseDTO(null, "GLA", "Desc", 6, "ET", null);

        assertThatThrownBy(() -> errorService.addCourse(input))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("creating course");
    }

    @Test
    void updateCourse_shouldPersistChanges() {
        int id = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));

        CourseDTO updated = service.updateCourse(new CourseDTO(id, "GLA 2", "Desc2", 8, "CC", null));

        assertThat(updated.name()).isEqualTo("GLA 2");
        assertThat(updated.credits()).isEqualTo(8);
    }

    @Test
    void deleteCourse_shouldDeleteExistingCourse() {
        int id = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));

        service.deleteCourse(id);

        assertThat(service.getCourseById(id)).isEmpty();
    }

    @Test
    void deleteCourseWithVersion_shouldDeleteExistingCourse() {
        int id = courseDAO.create(new CourseDTO(null, "GLA", "Desc", 6, "ET", null));

        service.deleteCourse(id, 0L);

        assertThat(service.getCourseById(id)).isEmpty();
    }

    @Test
    void deleteCourse_shouldFailWhenCourseMissing() {
        assertThatThrownBy(() -> service.deleteCourse(9999))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Course not found");
    }

    private static final class CreateFailingCourseDao implements DAO<Integer, CourseDTO> {
        @Override
        public Optional<CourseDTO> get(Integer id) {
            return Optional.empty();
        }

        @Override
        public List<CourseDTO> getAll() {
            return List.of();
        }

        @Override
        public Integer create(CourseDTO object) throws SQLException {
            throw new SQLException("boom");
        }

        @Override
        public void update(CourseDTO object) {
            // no-op
        }

        @Override
        public void delete(CourseDTO object) {
            // no-op
        }
    }
}
