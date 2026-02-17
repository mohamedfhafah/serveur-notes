package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CourseModuleTest {

    private final CourseModule module = new CourseModule();
    private final StudentModule studentModule = new StudentModule();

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
    void provideCourseService_shouldReturnService() {
        CourseService service = module.provideCourseService(courseDAO());

        assertThat(service).isNotNull();
    }

    @Test
    void provideCourseFacade_shouldReturnFacade() {
        CourseService courseService = module.provideCourseService(courseDAO());
        StudentService studentService = studentModule.provideStudentService(studentDAO(), courseDAO(), teacherDAO());

        CourseFacade facade = module.provideCourseFacade(courseService, studentService);

        assertThat(facade).isNotNull();
    }
}