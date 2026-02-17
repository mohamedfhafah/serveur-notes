package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacadeImpl;
import fr.univ_amu.fr.formation.m1info.gla.service.TeacherService;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;

/**
 * Leaf module responsible for everything related to teachers.
 * Provides TeacherService and TeacherFacade.
 */
public class TeacherModule extends AbstractModule {

    @Provides
    @Singleton
    public TeacherService provideTeacherService(@Named("teacherDAO") DAO<Integer, TeacherDTO> teacherDAO) {
        return new TeacherService(teacherDAO);
    }

    @Provides
    @Singleton
    public TeacherFacade provideTeacherFacade(TeacherService teacherService) {
        return new TeacherFacadeImpl(teacherService);
    }
}