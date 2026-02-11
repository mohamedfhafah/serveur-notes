package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    /**
     * Ensures unsupported operations throw a clear exception.
     */
    @Test
    void addTeacher_throwsUnsupportedOperation() {
        TeacherFacade facade = new TeacherFacadeImpl(null);
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie", "", "");

        assertThatThrownBy(() -> facade.addTeacher(teacher))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
