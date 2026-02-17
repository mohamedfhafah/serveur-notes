package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.controller.ConcreteAppController;
import fr.univ_amu.fr.formation.m1info.gla.facade.CourseFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.StudentFacade;
import fr.univ_amu.fr.formation.m1info.gla.facade.TeacherFacade;
import fr.univ_amu.fr.formation.m1info.gla.view.ConcreteWebView;
import fr.univ_amu.fr.formation.m1info.gla.view.WebView;


public class ProductionModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(WebView.class).to(ConcreteWebView.class).in(Singleton.class);

        install(new PersistenceModule());
        install(new StudentModule());
        install(new CourseModule());
        install(new TeacherModule());
    }

    @Provides
    @Singleton
    public AppController provideAppController(StudentFacade studentFacade,
                                              CourseFacade courseFacade,
                                              TeacherFacade teacherFacade) {
        return new ConcreteAppController(studentFacade, courseFacade, teacherFacade);
    }
}
