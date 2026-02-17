package fr.univ_amu.fr.formation.m1info.gla.config;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;


class ProductionModuleTest {

    private final ProductionModule module = new ProductionModule();
    private final StudentModule studentModule = new StudentModule();
    private final CourseModule courseModule = new CourseModule();
    private final TeacherModule teacherModule = new TeacherModule();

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
    void provideAppController_shouldReturnConcreteController() {
        TeacherFacade teacherFacade = teacherModule.provideTeacherFacade(
                teacherModule.provideTeacherService(teacherDAO()));

        CourseFacade courseFacade = courseModule.provideCourseFacade(
                courseModule.provideCourseService(courseDAO()),
                studentModule.provideStudentService(studentDAO(), courseDAO(), teacherDAO()));

        StudentFacade studentFacade = studentModule.provideStudentFacade(
                studentModule.provideStudentService(studentDAO(), courseDAO(), teacherDAO()));

        AppController appController = module.provideAppController(studentFacade, courseFacade, teacherFacade);

        assertThat(appController).isInstanceOf(ConcreteAppController.class);
    }
}