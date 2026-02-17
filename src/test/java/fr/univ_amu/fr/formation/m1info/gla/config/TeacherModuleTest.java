package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TeacherModuleTest {

    private final TeacherModule module = new TeacherModule();

    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Test
    void provideTeacherService_shouldReturnService() {
        TeacherService service = module.provideTeacherService(teacherDAO());

        assertThat(service).isNotNull();
    }

    @Test
    void provideTeacherFacade_shouldReturnFacade() {
        TeacherService teacherService = module.provideTeacherService(teacherDAO());

        TeacherFacade facade = module.provideTeacherFacade(teacherService);

        assertThat(facade).isNotNull();
    }
}