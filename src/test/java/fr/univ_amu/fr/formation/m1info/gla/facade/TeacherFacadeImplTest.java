package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TeacherFacadeImpl}.
 */
class TeacherFacadeImplTest {

    /**
     * Ensures the placeholder facade returns empty results.
     */
    @Test
    void returnsEmptyTeachers() {
        TeacherFacade facade = new TeacherFacadeImpl(null);

        assertThat(facade.getAllTeachers()).isEmpty();
        assertThat(facade.getTeacherById(1)).isEmpty();
    }

    @Test
    void addTeacher_delegatesToService() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie");
        when(service.addTeacher(teacher)).thenReturn(teacher);

        assertThat(facade.addTeacher(teacher)).isEqualTo(teacher);
        verify(service).addTeacher(teacher);
    }
}
