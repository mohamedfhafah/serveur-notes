package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TeacherFacadeImpl}.
 */
class TeacherFacadeImplTest {

    /**
     * Ensures the placeholder facade returns empty results.
     */
    @Test
    void getAllTeachers_returnsEmptyWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        assertThat(facade.getAllTeachers()).isEmpty();
    }

    @Test
    void getTeacherById_returnsEmptyWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        assertThat(facade.getTeacherById(1)).isEmpty();
    }

    @Test
    void addTeacher_delegatesToService() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie");
        when(service.addTeacher(teacher)).thenReturn(teacher);
        assertThat(facade.addTeacher(teacher)).isEqualTo(teacher);
    }

    @Test
    void addTeacher_throwsWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie");

        assertThatThrownBy(() -> facade.addTeacher(teacher))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TeacherService is required");
    }

    @Test
    void findTeachers_returnsEmptyWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        assertThat(facade.findTeachers("name", "surname")).isEmpty();
    }

    @Test
    void findTeachers_delegatesToServiceAndNormalizesNulls() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        when(service.findTeachers("", "")).thenReturn(List.of(new TeacherDTO(1, "N", "S")));

        assertThat(facade.findTeachers(null, null)).hasSize(1);
    }

    @Test
    void findTeachers_delegatesToServiceWithNormalizedValues() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        when(service.findTeachers("", "")).thenReturn(List.of());

        facade.findTeachers(null, null);

        verify(service).findTeachers("", "");
    }

    @Test
    void updateTeacher_delegatesToService() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        TeacherDTO teacher = new TeacherDTO(2, "A", "B");
        when(service.updateTeacher(teacher)).thenReturn(teacher);

        assertThat(facade.updateTeacher(teacher)).isEqualTo(teacher);
    }

    @Test
    void updateTeacher_throwsWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie");

        assertThatThrownBy(() -> facade.updateTeacher(teacher))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TeacherService is required");
    }

    @Test
    void deleteTeacher_delegatesToServiceWhenAvailable() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);

        facade.deleteTeacher(3);

        verify(service).deleteTeacher(3);
    }

    @Test
    void deleteTeacherWithVersion_delegatesToServiceWhenAvailable() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);

        facade.deleteTeacher(3, 2L);

        verify(service).deleteTeacher(3, 2L);
    }

    @Test
    void deleteTeacherWithVersion_throwsWhenServiceIsNull() {
        TeacherFacade facade = new TeacherFacadeImpl(null);

        assertThatThrownBy(() -> facade.deleteTeacher(3, 2L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("TeacherService is required");
    }

    @Test
    void getTeacherById_delegatesToServiceWhenAvailable() {
        TeacherService service = mock(TeacherService.class);
        TeacherFacade facade = new TeacherFacadeImpl(service);
        TeacherDTO teacher = new TeacherDTO(3, "Alice", "Martin");
        when(service.getTeacherById(3)).thenReturn(Optional.of(teacher));

        assertThat(facade.getTeacherById(3)).contains(teacher);
    }
}
