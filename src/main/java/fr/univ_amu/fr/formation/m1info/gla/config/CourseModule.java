package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;


public class CourseModule extends AbstractModule {

    @Provides
    @Singleton
    public CourseService provideCourseService(@Named("courseDAO") DAO<Integer, CourseDTO> courseDAO) {
        return new CourseService(courseDAO);
    }

    @Provides
    @Singleton
    public CourseFacade provideCourseFacade(CourseService courseService, StudentService studentService) {
        return new CourseFacadeImpl(courseService, studentService);
    }
}