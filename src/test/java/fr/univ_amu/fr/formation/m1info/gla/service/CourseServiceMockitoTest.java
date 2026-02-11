package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires avec Mockito
 */
@ExtendWith(MockitoExtension.class)
class CourseServiceMockitoTest {

    private static final String COURSE_NAME_JAVA = "Java";
    private static final String COURSE_NAME_JAVA_AVANCE = "Java Avance";
    private static final String COURSE_NAME_JAVA_BASIQUE = "Java Basique";
    private static final String COURSE_NAME_SQL = "SQL";
    private static final String COURSE_DESC_JAVA = "Programmation Java";
    private static final String COURSE_DESC_SQL = "Base de donnees";

    @Mock
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;

    private CourseService courseService;
    private List<Teacher> teachers;

    @BeforeEach
    void setUp() {
        teachers = new ArrayList<>();
        teachers.add(new Teacher(0, "Dupont", "Jean"));
        courseService = new CourseService(courseDAO, teachers);
    }

    @Test
    @DisplayName("findAllCourses devrait retourner le bon nombre de cours")
    void findAllCourses_shouldReturnCorrectSize() {
        List<CourseDTO> expectedCourses = List.of(
                new CourseDTO(1, COURSE_NAME_JAVA, COURSE_DESC_JAVA, 6, "ET", 0),
                new CourseDTO(2, COURSE_NAME_SQL, COURSE_DESC_SQL, 3, "0.5*ET + 0.5*TP", 0)
        );
        when(courseDAO.getAll()).thenReturn(expectedCourses);

        List<CourseDTO> result = courseService.findAllCourses();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("findAllCourses devrait appeler le DAO")
    void findAllCourses_shouldCallDAO() {
        when(courseDAO.getAll()).thenReturn(List.of());

        courseService.findAllCourses();

        verify(courseDAO).getAll();
    }

    @Test
    @DisplayName("getCourseById devrait retourner un Optional present quand le cours existe")
    void getCourseById_shouldReturnPresent_whenExists() {
        CourseDTO expectedCourse = new CourseDTO(1, COURSE_NAME_JAVA, COURSE_DESC_JAVA, 6, "ET", 0);
        when(courseDAO.get(1)).thenReturn(Optional.of(expectedCourse));

        Optional<CourseDTO> result = courseService.getCourseById(1);

        assertThat(result).isPresent();
    }

    @Test
    @DisplayName("getCourseById devrait retourner le bon nom de cours")
    void getCourseById_shouldReturnCorrectName() {
        CourseDTO expectedCourse = new CourseDTO(1, COURSE_NAME_JAVA, COURSE_DESC_JAVA, 6, "ET", 0);
        when(courseDAO.get(1)).thenReturn(Optional.of(expectedCourse));

        Optional<CourseDTO> result = courseService.getCourseById(1);

        assertThat(result.get().name()).isEqualTo(COURSE_NAME_JAVA);
    }

    @Test
    @DisplayName("getCourseById devrait retourner Optional vide si le cours n'existe pas")
    void getCourseById_shouldReturnEmpty_whenNotExists() {
        when(courseDAO.get(999)).thenReturn(Optional.empty());

        Optional<CourseDTO> result = courseService.getCourseById(999);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findCourseByName devrait retourner le bon nombre de cours filtrés")
    void findCourseByName_shouldReturnCorrectSize() {
        List<CourseDTO> allCourses = List.of(
                new CourseDTO(1, COURSE_NAME_JAVA_AVANCE, "Programmation Java avancee", 6, "ET", 0),
                new CourseDTO(2, COURSE_NAME_SQL, COURSE_DESC_SQL, 3, "ET", 0),
                new CourseDTO(3, COURSE_NAME_JAVA_BASIQUE, "Introduction a Java", 6, "ET", 0)
        );
        when(courseDAO.getAll()).thenReturn(allCourses);

        List<CourseDTO> result = courseService.findCourseByName(COURSE_NAME_JAVA);

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("findCourseByName devrait retourner liste vide si aucun cours ne correspond")
    void findCourseByName_shouldReturnEmpty_whenNoMatch() {
        List<CourseDTO> allCourses = List.of(
                new CourseDTO(1, COURSE_NAME_JAVA, COURSE_DESC_JAVA, 6, "ET", 0),
                new CourseDTO(2, COURSE_NAME_SQL, COURSE_DESC_SQL, 3, "ET", 0)
        );
        when(courseDAO.getAll()).thenReturn(allCourses);

        List<CourseDTO> result = courseService.findCourseByName("Python");

        assertThat(result).isEmpty();
    }
}