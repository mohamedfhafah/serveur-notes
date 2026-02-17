package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CourseFacadeImpl}.
 */
class CourseFacadeImplTest {

    /**
     * Ensures null name filters are normalized to empty strings.
     */
    @Test
    void findCoursesByName_handlesNulls() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        List<CourseDTO> courses = List.of();
        when(courseService.findCourseByName("")).thenReturn(courses);

        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        assertThat(facade.findCoursesByName(null)).isEqualTo(courses);
    }

    /**
     * Ensures formula variable names are delegated to CourseService.
     */
    @Test
    void getGradeNamesFromFormula_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseDTO course = new CourseDTO(1, "Java", "Intro", 6, "ET", 0);
        Set<String> names = Set.of("ET");
        when(courseService.getGradeNamesFromFormula(course)).thenReturn(names);

        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        assertThat(facade.getGradeNamesFromFormula(course)).isEqualTo(names);
    }

    /**
     * Ensures enrolled students are delegated to StudentService.
     */
    @Test
    void getStudentsByCourse_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        List<StudentDTO> students = List.of(new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of()));
        when(studentService.getStudentsByCourse(10)).thenReturn(students);

        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        assertThat(facade.getStudentsByCourse(10)).isEqualTo(students);
    }

    /**
     * Ensures mark submission is delegated to StudentService.
     */
    @Test
    void addMarkToStudent_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);

        facade.addMarkToStudent(1, 2, "ET", 12.5);

        verify(studentService).addMarkToStudent(1, 2, "ET", 12.5);
    }

    @Test
    void addCourse_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        CourseDTO course = new CourseDTO(1, "Java", "Intro", 6, "ET", 0);
        when(courseService.addCourse(course)).thenReturn(course);

        assertThat(facade.addCourse(course)).isEqualTo(course);
    }

    @Test
    void getCourseById_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        CourseDTO course = new CourseDTO(4, "IA", "Intro IA", 6, "ET", 1);
        when(courseService.getCourseById(4)).thenReturn(Optional.of(course));

        assertThat(facade.getCourseById(4)).contains(course);
    }

    @Test
    void updateCourse_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        CourseDTO course = new CourseDTO(4, "IA", "Intro IA", 6, "ET", 1);
        when(courseService.updateCourse(course)).thenReturn(course);

        assertThat(facade.updateCourse(course)).isEqualTo(course);
    }

    @Test
    void deleteCourse_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);

        facade.deleteCourse(8);

        verify(courseService).deleteCourse(8);
    }

    @Test
    void deleteCourseWithVersion_delegatesToService() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);

        facade.deleteCourse(8, 3L);

        verify(courseService).deleteCourse(8, 3L);
    }
}
