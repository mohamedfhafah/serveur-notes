package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcreteAppControllerTest {

    @Mock
    private StudentService studentService;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private ConcreteAppController appController;

    @Test
    @DisplayName("getAllStudents calls findStudent with empty strings")
    void getAllStudents() {
        when(studentService.findStudent("", "")).thenReturn(Collections.emptyList());
        appController.getAllStudents();
        verify(studentService).findStudent("", "");
    }

    @Test
    @DisplayName("findStudents delegates to service")
    void findStudents() {
        appController.findStudents("Doe", "John");
        verify(studentService).findStudent("Doe", "John");
    }

    @Test
    @DisplayName("getAllCourses delegates to findAllCourses")
    void getAllCourses() {
        when(courseService.findAllCourses()).thenReturn(Collections.emptyList());
        appController.getAllCourses();
        verify(courseService).findAllCourses();
    }

    @Test
    @DisplayName("addMarkToStudent delegates to StudentService")
    void addMarkToStudent() {
        appController.addMarkToStudent(1, 2, "Exam", 15.0);
        verify(studentService).addMarkToStudent(1, 2, "Exam", 15.0);
    }
}
