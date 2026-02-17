package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;


public class StudentModule extends AbstractModule {

    @Provides
    @Singleton
    public StudentService provideStudentService(
            @Named("studentDAO") DAO<Integer, StudentDTO> studentDAO,
            @Named("courseDAO") DAO<Integer, CourseDTO> courseDAO,
            @Named("teacherDAO") DAO<Integer, TeacherDTO> teacherDAO) {
        return new StudentService(studentDAO, courseDAO, teacherDAO);
    }

    @Provides
    @Singleton
    public StudentFacade provideStudentFacade(StudentService studentService) {
        return new StudentFacadeImpl(studentService);
    }
}