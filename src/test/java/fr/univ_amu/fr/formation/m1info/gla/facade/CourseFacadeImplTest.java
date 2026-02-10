package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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
        verify(courseService).findCourseByName("");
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
        verify(courseService).getGradeNamesFromFormula(course);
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
        verify(studentService).getStudentsByCourse(10);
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

    /**
     * Ensures unsupported operations throw a clear exception.
     */
    @Test
    void addCourse_throwsUnsupportedOperation() {
        CourseService courseService = mock(CourseService.class);
        StudentService studentService = mock(StudentService.class);
        CourseFacade facade = new CourseFacadeImpl(courseService, studentService);
        CourseDTO course = new CourseDTO(1, "Java", "Intro", 6, "ET", 0);

        assertThatThrownBy(() -> facade.addCourse(course))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
