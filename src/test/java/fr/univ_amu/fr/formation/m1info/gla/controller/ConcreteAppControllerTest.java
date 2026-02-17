package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConcreteAppController} delegation behavior.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings({
        "PMD.UnitTestContainsTooManyAsserts",
        "PMD.AvoidDuplicateLiterals"
})
class ConcreteAppControllerTest {

    @Mock
    private StudentFacade studentFacade;

    @Mock
    private CourseFacade courseFacade;

    @Mock
    private TeacherFacade teacherFacade;

    @InjectMocks
    private ConcreteAppController appController;

    /**
     * Ensures student listing is delegated to the student facade.
     */
    @Test
    @DisplayName("getAllStudents calls findStudent with empty strings")
    void getAllStudents() {
        when(studentFacade.getAllStudents()).thenReturn(Collections.emptyList());
        appController.getAllStudents();
        verify(studentFacade).getAllStudents();
    }

    /**
     * Ensures student search parameters are forwarded to the student facade.
     */
    @Test
    @DisplayName("findStudents delegates to service")
    void findStudents() {
        appController.findStudents("Doe", "John");
        verify(studentFacade).findStudents("Doe", "John");
    }

    /**
     * Ensures course listing is delegated to the course facade.
     */
    @Test
    @DisplayName("getAllCourses delegates to findAllCourses")
    void getAllCourses() {
        when(courseFacade.getAllCourses()).thenReturn(Collections.emptyList());
        appController.getAllCourses();
        verify(courseFacade).getAllCourses();
    }

    /**
     * Ensures mark submission is delegated to the course facade.
     */
    @Test
    @DisplayName("addMarkToStudent delegates to StudentService")
    void addMarkToStudent() {
        appController.addMarkToStudent(1, 2, "Exam", 15.0);
        verify(courseFacade).addMarkToStudent(1, 2, "Exam", 15.0);
    }

    @Test
    void studentOperations_shouldDelegate() {
        StudentDTO student = new StudentDTO(1, "A", "B", List.of(), Map.of());
        GradeDTO grades = new GradeDTO(Map.of());
        when(studentFacade.getStudentById(1)).thenReturn(Optional.of(student));
        when(studentFacade.addStudent(student)).thenReturn(student);
        when(studentFacade.updateStudent(student)).thenReturn(student);
        when(studentFacade.getStudentGrades(student)).thenReturn(grades);

        assertThat(appController.getStudentById(1)).contains(student);
        assertThat(appController.addStudent(student)).isEqualTo(student);
        assertThat(appController.updateStudent(student)).isEqualTo(student);
        assertThat(appController.getStudentGrades(student)).isEqualTo(grades);

        appController.deleteStudent(1);
        appController.deleteStudent(1, 2L);
        appController.createStudent("Name", "Surname");

        verify(studentFacade).deleteStudent(1);
        verify(studentFacade).deleteStudent(1, 2L);
        verify(studentFacade, times(2)).addStudent(any(StudentDTO.class));
    }

    @Test
    void courseOperations_shouldDelegate() {
        CourseDTO course = new CourseDTO(1, "GLA", "Desc", 6, "ET", 1);
        when(courseFacade.findCoursesByName("GLA")).thenReturn(List.of(course));
        when(courseFacade.getCourseById(1)).thenReturn(Optional.of(course));
        when(courseFacade.addCourse(course)).thenReturn(course);
        when(courseFacade.updateCourse(course)).thenReturn(course);
        when(courseFacade.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET"));
        when(courseFacade.getStudentsByCourse(1)).thenReturn(List.of());

        assertThat(appController.findCoursesByName("GLA")).containsExactly(course);
        assertThat(appController.getCourseById(1)).contains(course);
        assertThat(appController.addCourse(course)).isEqualTo(course);
        assertThat(appController.updateCourse(course)).isEqualTo(course);
        assertThat(appController.getGradeNamesFromFormula(course)).contains("ET");
        assertThat(appController.getStudentsByCourse(1)).isEmpty();

        appController.deleteCourse(1);
        appController.deleteCourse(1, 3L);
        appController.createCourse("X", null, null);

        verify(courseFacade).deleteCourse(1);
        verify(courseFacade).deleteCourse(1, 3L);
        verify(courseFacade, atLeastOnce()).addCourse(any(CourseDTO.class));
    }

    @Test
    void teacherOperations_shouldDelegate() {
        TeacherDTO teacher = new TeacherDTO(1, "Prof", "X");
        when(teacherFacade.getAllTeachers()).thenReturn(List.of(teacher));
        when(teacherFacade.findTeachers("Prof", "X")).thenReturn(List.of(teacher));
        when(teacherFacade.getTeacherById(1)).thenReturn(Optional.of(teacher));
        when(teacherFacade.addTeacher(teacher)).thenReturn(teacher);
        when(teacherFacade.updateTeacher(teacher)).thenReturn(teacher);

        assertThat(appController.getAllTeachers()).containsExactly(teacher);
        assertThat(appController.findTeachers("Prof", "X")).containsExactly(teacher);
        assertThat(appController.getTeacherById(1)).contains(teacher);
        assertThat(appController.addTeacher(teacher)).isEqualTo(teacher);
        assertThat(appController.updateTeacher(teacher)).isEqualTo(teacher);

        appController.createTeacher("Prof", "Y");
        appController.deleteTeacher(1);
        appController.deleteTeacher(1, 4L);

        verify(teacherFacade, times(2)).addTeacher(any(TeacherDTO.class));
        verify(teacherFacade).deleteTeacher(1);
        verify(teacherFacade).deleteTeacher(1, 4L);
    }

    @Test
    void updateTeacherByFields_shouldThrowWhenTeacherMissing() {
        when(teacherFacade.getTeacherById(404)).thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> appController.updateTeacher(404, "A", "B"));
    }

    @Test
    void updateTeacherByFields_shouldUseCurrentVersion() {
        when(teacherFacade.getTeacherById(2)).thenReturn(Optional.of(new TeacherDTO(2, "Old", "Name", 7L)));

        appController.updateTeacher(2, "New", "Teacher");

        verify(teacherFacade).updateTeacher(new TeacherDTO(2, "New", "Teacher", 7L));
    }
}
