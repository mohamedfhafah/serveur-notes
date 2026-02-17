package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link StudentFacadeImpl}.
 */
class StudentFacadeImplTest {

    /**
     * Ensures getAllStudents delegates to StudentService with empty filters.
     */
    @Test
    void getAllStudents_delegatesToService() {
        StudentService service = mock(StudentService.class);
        List<StudentDTO> students = List.of(new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of()));
        when(service.findStudent("", "")).thenReturn(students);

        StudentFacade facade = new StudentFacadeImpl(service);
        assertThat(facade.getAllStudents()).isEqualTo(students);
    }

    /**
     * Ensures null search filters are normalized to empty strings.
     */
    @Test
    void findStudents_handlesNulls() {
        StudentService service = mock(StudentService.class);
        List<StudentDTO> students = List.of();
        when(service.findStudent("", "")).thenReturn(students);

        StudentFacade facade = new StudentFacadeImpl(service);
        assertThat(facade.findStudents(null, null)).isEqualTo(students);
    }

    /**
     * Ensures grade computation is delegated to StudentService.
     */
    @Test
    void getStudentGrades_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentDTO student = new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of());
        GradeDTO grades = new GradeDTO(Map.of());
        when(service.getStudentGradeDTO(student)).thenReturn(grades);

        StudentFacade facade = new StudentFacadeImpl(service);
        assertThat(facade.getStudentGrades(student)).isEqualTo(grades);
    }

    @Test
    void addStudent_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);
        StudentDTO student = new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of());
        when(service.addStudent(student)).thenReturn(student);
        assertThat(facade.addStudent(student)).isEqualTo(student);
    }

    @Test
    void getStudentById_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);
        StudentDTO student = new StudentDTO(3, "Lou", "Martin", List.of(), Map.of());
        when(service.getStudentById(3)).thenReturn(Optional.of(student));

        assertThat(facade.getStudentById(3)).contains(student);
    }

    @Test
    void updateStudent_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);
        StudentDTO student = new StudentDTO(2, "Ana", "Durand", List.of(), Map.of());
        when(service.updateStudent(student)).thenReturn(student);

        assertThat(facade.updateStudent(student)).isEqualTo(student);
    }

    @Test
    void deleteStudent_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);

        facade.deleteStudent(9);

        verify(service).deleteStudent(9);
    }

    @Test
    void deleteStudentWithVersion_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);

        facade.deleteStudent(9, 4L);

        verify(service).deleteStudent(9, 4L);
    }
}
