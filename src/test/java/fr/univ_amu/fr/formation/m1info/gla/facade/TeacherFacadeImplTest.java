package fr.univ_amu.fr.formation.m1info.gla.facade;

import fr.univ_amu.fr.formation.m1info.gla.data.TeacherDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeacherFacadeImplTest {

    @Test
    void returnsEmptyTeachers() {
        TeacherFacade facade = new TeacherFacadeImpl();

        assertThat(facade.getAllTeachers()).isEmpty();
        assertThat(facade.getTeacherById(1)).isEmpty();
    }

    @Test
    void addTeacher_throwsUnsupportedOperation() {
        TeacherFacade facade = new TeacherFacadeImpl();
        TeacherDTO teacher = new TeacherDTO(1, "Durand", "Marie");

        assertThatThrownBy(() -> facade.addTeacher(teacher))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
