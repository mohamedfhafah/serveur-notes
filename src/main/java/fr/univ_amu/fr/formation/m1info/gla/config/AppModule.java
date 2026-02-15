package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.google.inject.name.Names;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.*;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import io.javalin.Javalin;
import fr.univ_amu.fr.formation.m1info.gla.data.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

/**
 * TP3 - Module Guice pour l'injection de dependances
 */
public class AppModule extends AbstractModule {

    private final Properties properties;

    public AppModule() {
        this.properties = loadProperties();
    }

    public AppModule(Properties properties) {
        this.properties = properties;
    }

    private Properties loadProperties() {
        Properties props = new Properties();
        // Utiliser Thread.currentThread().getContextClassLoader() au lieu de getClass().getClassLoader()
        try (InputStream input = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("configuration.properties")) {
            if (input != null) {
                props.load(input);
            } else {
                setDefaultProperties(props);
            }
        } catch (IOException e) {
            setDefaultProperties(props);
        }
        return props;
    }

    private void setDefaultProperties(Properties props) {
        props.setProperty("dao_type", "memory");
        props.setProperty("db_url", "jdbc:hsqldb:mem:mymemdb");
        props.setProperty("db_username", "SA");
        props.setProperty("db_password", "");
    }

    @Override
    protected void configure() {
        Names.bindProperties(binder(), properties);
    }

    @Provides
    @Singleton
    @Named("teacherDAO")
    public InMemoryDAO<Integer, IntegerFactory, TeacherDTO> provideTeacherDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    @Named("courseDAO")
    public InMemoryDAO<Integer, IntegerFactory, CourseDTO> provideCourseDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    @Named("studentDAO")
    public InMemoryDAO<Integer, IntegerFactory, StudentDTO> provideStudentDAO() {
        return new InMemoryDAO<>(new IntegerFactory(-1));
    }

    @Provides
    @Singleton
    public List<Teacher> provideTeachers(@Named("teacherDAO") InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO) {
        TeacherConvertor convertor = new TeacherConvertor();
        return teacherDAO.getAll().stream()
                .map(convertor::fromDTO)
                .toList();
    }

    @Provides
    @Singleton
    public List<Course> provideCourses(
            @Named("courseDAO") InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO,
            List<Teacher> teachers) {
        CourseConvertor convertor = new CourseConvertor(teachers);
        return courseDAO.getAll().stream()
                .map(convertor::fromDTO)
                .toList();
    }

    @Provides
    @Singleton
    public Javalin provideJavalin() {
        return new JavalinConfig().getApp();
    }
}