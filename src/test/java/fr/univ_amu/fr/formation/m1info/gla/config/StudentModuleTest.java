package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StudentModuleTest {

    private final StudentModule module = new StudentModule();

    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Test
    void provideStudentService_shouldReturnService() {
        StudentService service = module.provideStudentService(studentDAO(), courseDAO(), teacherDAO());

        assertThat(service).isNotNull();
    }

    @Test
    void provideStudentFacade_shouldReturnFacade() {
        StudentService studentService = module.provideStudentService(studentDAO(), courseDAO(), teacherDAO());

        StudentFacade facade = module.provideStudentFacade(studentService);

        assertThat(facade).isNotNull();
    }
}