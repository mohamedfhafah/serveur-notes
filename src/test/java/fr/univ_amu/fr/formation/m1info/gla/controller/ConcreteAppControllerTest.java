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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConcreteAppControllerTest {

    private static final String NAME_PROF = "Prof";
    private static final String SURNAME_X = "X";
    private static final String COURSE_NAME_GLA = "GLA";
    private static final String COURSE_DESC = "Desc";

    @Mock
    private StudentFacade studentFacade;

    @Mock
    private CourseFacade courseFacade;

    @Mock
    private TeacherFacade teacherFacade;

    @InjectMocks
    private ConcreteAppController appController;

    @Test
    @DisplayName("getAllStudents delegates to facade")
    void getAllStudents_shouldDelegate() {
        when(studentFacade.getAllStudents()).thenReturn(Collections.emptyList());

        appController.getAllStudents();

        verify(studentFacade).getAllStudents();
    }

    @Test
    void findStudents_shouldDelegate() {
        appController.findStudents("Doe", "John");

        verify(studentFacade).findStudents("Doe", "John");
    }

    @Test
    void getStudentById_shouldReturnFacadeValue() {
        StudentDTO student = new StudentDTO(1, "A", "B", List.of(), Map.of());
        when(studentFacade.getStudentById(1)).thenReturn(Optional.of(student));

        assertThat(appController.getStudentById(1)).contains(student);
    }

    @Test
    void addStudent_shouldReturnFacadeValue() {
        StudentDTO student = new StudentDTO(1, "A", "B", List.of(), Map.of());
        when(studentFacade.addStudent(student)).thenReturn(student);

        assertThat(appController.addStudent(student)).isEqualTo(student);
    }

    @Test
    void updateStudent_shouldReturnFacadeValue() {
        StudentDTO student = new StudentDTO(1, "A", "B", List.of(), Map.of());
        when(studentFacade.updateStudent(student)).thenReturn(student);

        assertThat(appController.updateStudent(student)).isEqualTo(student);
    }

    @Test
    void deleteStudent_shouldDelegate() {
        appController.deleteStudent(5);

        verify(studentFacade).deleteStudent(5);
    }

    @Test
    void deleteStudentWithVersion_shouldDelegate() {
        appController.deleteStudent(5, 3L);

        verify(studentFacade).deleteStudent(5, 3L);
    }

    @Test
    void createStudent_shouldBuildStudentAndDelegate() {
        appController.createStudent("Name", "Surname", List.of());

        verify(studentFacade).addStudent(argThat(student ->
                "Name".equals(student.name()) && "Surname".equals(student.surname())));
    }

    @Test
    void getStudentGrades_shouldReturnFacadeValue() {
        StudentDTO student = new StudentDTO(1, "A", "B", List.of(), Map.of());
        GradeDTO grades = new GradeDTO(Map.of());
        when(studentFacade.getStudentGrades(student)).thenReturn(grades);

        assertThat(appController.getStudentGrades(student)).isEqualTo(grades);
    }

    @Test
    @DisplayName("getAllCourses delegates to facade")
    void getAllCourses_shouldDelegate() {
        when(courseFacade.getAllCourses()).thenReturn(Collections.emptyList());

        appController.getAllCourses();

        verify(courseFacade).getAllCourses();
    }

    @Test
    void findCoursesByName_shouldReturnFacadeValue() {
        CourseDTO course = new CourseDTO(1, COURSE_NAME_GLA, COURSE_DESC, 6, "ET", 1);
        when(courseFacade.findCoursesByName(COURSE_NAME_GLA)).thenReturn(List.of(course));

        assertThat(appController.findCoursesByName(COURSE_NAME_GLA)).containsExactly(course);
    }

    @Test
    void getCourseById_shouldReturnFacadeValue() {
        CourseDTO course = new CourseDTO(1, COURSE_NAME_GLA, COURSE_DESC, 6, "ET", 1);
        when(courseFacade.getCourseById(1)).thenReturn(Optional.of(course));

        assertThat(appController.getCourseById(1)).contains(course);
    }

    @Test
    void addCourse_shouldReturnFacadeValue() {
        CourseDTO course = new CourseDTO(1, COURSE_NAME_GLA, COURSE_DESC, 6, "ET", 1);
        when(courseFacade.addCourse(course)).thenReturn(course);

        assertThat(appController.addCourse(course)).isEqualTo(course);
    }

    @Test
    void updateCourse_shouldReturnFacadeValue() {
        CourseDTO course = new CourseDTO(1, COURSE_NAME_GLA, COURSE_DESC, 6, "ET", 1);
        when(courseFacade.updateCourse(course)).thenReturn(course);

        assertThat(appController.updateCourse(course)).isEqualTo(course);
    }

    @Test
    void deleteCourse_shouldDelegate() {
        appController.deleteCourse(1);

        verify(courseFacade).deleteCourse(1);
    }

    @Test
    void deleteCourseWithVersion_shouldDelegate() {
        appController.deleteCourse(1, 3L);

        verify(courseFacade).deleteCourse(1, 3L);
    }

    @Test
    void createCourse_shouldBuildCourseAndDelegate() {
        appController.createCourse("X", "", 0, null, null);

        verify(courseFacade).addCourse(argThat(course ->
                "X".equals(course.name()) && "".equals(course.formula())));
    }

    @Test
    void getGradeNamesFromFormula_shouldReturnFacadeValue() {
        CourseDTO course = new CourseDTO(1, COURSE_NAME_GLA, COURSE_DESC, 6, "ET", 1);
        when(courseFacade.getGradeNamesFromFormula(course)).thenReturn(Set.of("ET"));

        assertThat(appController.getGradeNamesFromFormula(course)).contains("ET");
    }

    @Test
    void getStudentsByCourse_shouldReturnFacadeValue() {
        when(courseFacade.getStudentsByCourse(1)).thenReturn(List.of());

        assertThat(appController.getStudentsByCourse(1)).isEmpty();
    }

    @Test
    void addMarkToStudent_shouldDelegate() {
        appController.addMarkToStudent(1, 2, "Exam", 15.0);

        verify(courseFacade).addMarkToStudent(1, 2, "Exam", 15.0);
    }

    @Test
    void getAllTeachers_shouldReturnFacadeValue() {
        TeacherDTO teacher = new TeacherDTO(1, NAME_PROF, SURNAME_X);
        when(teacherFacade.getAllTeachers()).thenReturn(List.of(teacher));

        assertThat(appController.getAllTeachers()).containsExactly(teacher);
    }

    @Test
    void findTeachers_shouldReturnFacadeValue() {
        TeacherDTO teacher = new TeacherDTO(1, NAME_PROF, SURNAME_X);
        when(teacherFacade.findTeachers(NAME_PROF, SURNAME_X)).thenReturn(List.of(teacher));

        assertThat(appController.findTeachers(NAME_PROF, SURNAME_X)).containsExactly(teacher);
    }

    @Test
    void getTeacherById_shouldReturnFacadeValue() {
        TeacherDTO teacher = new TeacherDTO(1, NAME_PROF, SURNAME_X);
        when(teacherFacade.getTeacherById(1)).thenReturn(Optional.of(teacher));

        assertThat(appController.getTeacherById(1)).contains(teacher);
    }

    @Test
    void addTeacher_shouldReturnFacadeValue() {
        TeacherDTO teacher = new TeacherDTO(1, NAME_PROF, SURNAME_X);
        when(teacherFacade.addTeacher(teacher)).thenReturn(teacher);

        assertThat(appController.addTeacher(teacher)).isEqualTo(teacher);
    }

    @Test
    void createTeacher_shouldBuildTeacherAndDelegate() {
        appController.createTeacher(NAME_PROF, "Y");

        verify(teacherFacade).addTeacher(argThat(teacher ->
                NAME_PROF.equals(teacher.name()) && "Y".equals(teacher.surname())));
    }

    @Test
    void updateTeacherPayload_shouldReturnFacadeValue() {
        TeacherDTO teacher = new TeacherDTO(1, NAME_PROF, SURNAME_X);
        when(teacherFacade.updateTeacher(teacher)).thenReturn(teacher);

        assertThat(appController.updateTeacher(teacher)).isEqualTo(teacher);
    }

    @Test
    void updateTeacherByFields_shouldThrowWhenTeacherMissing() {
        when(teacherFacade.getTeacherById(404)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> appController.updateTeacher(404, "A", "B"));
    }

    @Test
    void updateTeacherByFields_shouldUseCurrentVersion() {
        when(teacherFacade.getTeacherById(2)).thenReturn(Optional.of(new TeacherDTO(2, "Old", "Name", 7L)));

        appController.updateTeacher(2, "New", "Teacher");

        verify(teacherFacade).updateTeacher(new TeacherDTO(2, "New", "Teacher", 7L));
    }

    @Test
    void deleteTeacher_shouldDelegate() {
        appController.deleteTeacher(1);

        verify(teacherFacade).deleteTeacher(1);
    }

    @Test
    void deleteTeacherWithVersion_shouldDelegate() {
        appController.deleteTeacher(1, 4L);

        verify(teacherFacade).deleteTeacher(1, 4L);
    }
}
