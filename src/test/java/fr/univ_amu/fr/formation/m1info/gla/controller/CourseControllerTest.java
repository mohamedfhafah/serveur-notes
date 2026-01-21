package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CourseControllerTest {

    @Test
    @DisplayName("GET /course/show retourne 404 si cours non trouvé")
    void showCourse_shouldReturn404WhenNotFound() {
        CourseService mockCourseService = mock(CourseService.class);
        StudentService mockStudentService = mock(StudentService.class);
        List<Teacher> teachers = new ArrayList<>();
        
        when(mockCourseService.getCourseById(999)).thenReturn(Optional.empty());

        Javalin app = Javalin.create();
        new CourseController(app, mockCourseService, mockStudentService, teachers);
        JavalinTest.test(app, (server, client) -> {
            var response = client.get("/course/show?id=999");
            assertThat(response.code()).isEqualTo(404);
        });
    }

    @Test
    @DisplayName("POST /course/find fonctionne")
    void findCourse_shouldWork() {
        CourseService mockCourseService = mock(CourseService.class);
        StudentService mockStudentService = mock(StudentService.class);
        List<Teacher> teachers = new ArrayList<>();
        
        List<CourseDTO> courses = List.of(
                new CourseDTO(1, "Java", "Intro", 6, "ET", 0));
        when(mockCourseService.findCourseByName("Java")).thenReturn(courses);
        
        Javalin app = Javalin.create();
        new CourseController(app, mockCourseService, mockStudentService, teachers);
        JavalinTest.test(app, (server, client) -> {
            var response = client.post("/course/find", "name=Java");
            verify(mockCourseService).findCourseByName("Java");
        });
    }
}
