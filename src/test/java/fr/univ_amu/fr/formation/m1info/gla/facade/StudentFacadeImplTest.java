package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class StudentFacadeImplTest {

    @Test
    void getAllStudents_delegatesToService() {
        StudentService service = mock(StudentService.class);
        List<StudentDTO> students = List.of(new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of()));
        when(service.findStudent("", "")).thenReturn(students);

        StudentFacade facade = new StudentFacadeImpl(service);

        assertThat(facade.getAllStudents()).isEqualTo(students);
        verify(service).findStudent("", "");
    }

    @Test
    void findStudents_handlesNulls() {
        StudentService service = mock(StudentService.class);
        List<StudentDTO> students = List.of();
        when(service.findStudent("", "")).thenReturn(students);

        StudentFacade facade = new StudentFacadeImpl(service);

        assertThat(facade.findStudents(null, null)).isEqualTo(students);
        verify(service).findStudent("", "");
    }

    @Test
    void getStudentGrades_delegatesToService() {
        StudentService service = mock(StudentService.class);
        StudentDTO student = new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of());
        GradeDTO grades = new GradeDTO(Map.of());
        when(service.getStudentGradeDTO(student)).thenReturn(grades);

        StudentFacade facade = new StudentFacadeImpl(service);

        assertThat(facade.getStudentGrades(student)).isEqualTo(grades);
        verify(service).getStudentGradeDTO(student);
    }

    @Test
    void addStudent_throwsUnsupportedOperation() {
        StudentService service = mock(StudentService.class);
        StudentFacade facade = new StudentFacadeImpl(service);
        StudentDTO student = new StudentDTO(1, "Dupont", "Jean", List.of(), Map.of());

        assertThatThrownBy(() -> facade.addStudent(student))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
