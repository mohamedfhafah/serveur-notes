package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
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
        // Given
        CourseService mockService = mock(CourseService.class);
        when(mockService.getCourseById(999)).thenReturn(Optional.empty());

        Javalin app = Javalin.create();
        new CourseController(app, mockService);

        JavalinTest.test(app, (server, client) -> {
            // When
            var response = client.get("/course/show?id=999");

            // Then
            assertThat(response.code()).isEqualTo(404);
        });
    }

    @Test
    @DisplayName("POST /course/find fonctionne")
    void findCourse_shouldWork() {
        // Given
        CourseService mockService = mock(CourseService.class);
        List<CourseDTO> courses = List.of(
                new CourseDTO(1, "Java", "Intro", 6, "ET", 0));
        when(mockService.findCourseByName("Java")).thenReturn(courses);

        Javalin app = Javalin.create();
        new CourseController(app, mockService);

        JavalinTest.test(app, (server, client) -> {
            // When - POST avec form data
            var response = client.post("/course/find", "name=Java");

            // Then - Le controller doit appeler le service
            verify(mockService).findCourseByName("Java");
        });
    }
}
