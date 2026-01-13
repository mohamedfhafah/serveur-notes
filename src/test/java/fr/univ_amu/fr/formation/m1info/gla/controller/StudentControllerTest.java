package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    @Test
    @DisplayName("GET /student/show retourne 404 si étudiant non trouvé")
    void showStudent_shouldReturn404WhenNotFound() {
        // Given
        StudentService mockService = mock(StudentService.class);
        when(mockService.getStudentById(999)).thenReturn(Optional.empty());

        Javalin app = Javalin.create();
        new StudentController(app, mockService);

        JavalinTest.test(app, (server, client) -> {
            // When
            var response = client.get("/student/show?id=999");

            // Then
            assertThat(response.code()).isEqualTo(404);
        });
    }

    @Test
    @DisplayName("POST /student/find fonctionne")
    void findStudent_shouldWork() {
        // Given
        StudentService mockService = mock(StudentService.class);
        List<StudentDTO> students = List.of(
                new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of()));
        when(mockService.findStudent("Dupont", "Jean")).thenReturn(students);

        Javalin app = Javalin.create();
        new StudentController(app, mockService);

        JavalinTest.test(app, (server, client) -> {
            // When - POST avec form data
            var response = client.post("/student/find", "name=Dupont&surname=Jean");

            // Then - Le controller doit appeler le service
            verify(mockService).findStudent("Dupont", "Jean");
        });
    }
}
