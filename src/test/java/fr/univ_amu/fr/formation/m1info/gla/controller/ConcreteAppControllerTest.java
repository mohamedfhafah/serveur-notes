package fr.univ_amu.fr.formation.m1info.gla.controller;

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

import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConcreteAppController} delegation behavior.
 */
@ExtendWith(MockitoExtension.class)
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
}
