package fr.univ_amu.fr.formation.m1info.gla.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import fr.univ_amu.fr.formation.m1info.gla.data.*;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.*;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;

import java.util.List;
import java.util.Map;

/**
 * Module Guice pour les tests - fournit des données de test
 * Ce n'est PAS une classe de test JUnit
 */
@SuppressWarnings("PMD.TestClassWithoutTestCases")
public class TestModule extends AbstractModule {

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    @Named("teacherDAO")
    public InMemoryDAO<Integer, IntegerFactory, TeacherDTO> provideTeacherDAO() {
        InMemoryDAO<Integer, IntegerFactory, TeacherDTO> dao =
            new InMemoryDAO<>(new IntegerFactory(-1));

        dao.create(new TeacherDTO(0, "Dupont", "Jean", "dupont.jean@univ.fr", "Informatique"));
        dao.create(new TeacherDTO(0, "Martin", "Marie", "martin.marie@univ.fr", "Mathematiques"));

        return dao;
    }

    @Provides
    @Singleton
    @Named("courseDAO")
    public InMemoryDAO<Integer, IntegerFactory, CourseDTO> provideCourseDAO() {
        InMemoryDAO<Integer, IntegerFactory, CourseDTO> dao =
            new InMemoryDAO<>(new IntegerFactory(-1));

        dao.create(new CourseDTO(0, "Programmation Java",
            "Introduction a Java", 6, "max(ET; 0.5*ET + 0.5*CC)", 0));
        dao.create(new CourseDTO(0, "Base de donnees",
            "SQL et modelisation", 3, "0.6*ET + 0.4*TP", 1));

        return dao;
    }

    @Provides
    @Singleton
    @Named("studentDAO")
    public InMemoryDAO<Integer, IntegerFactory, StudentDTO> provideStudentDAO() {
        InMemoryDAO<Integer, IntegerFactory, StudentDTO> dao =
            new InMemoryDAO<>(new IntegerFactory(-1));

        dao.create(new StudentDTO(0, "Etudiant", "Test",
            List.of(0, 1),
            Map.of(
                0, Map.of("ET", 12.0, "CC", 14.0),
                1, Map.of("ET", 15.0, "TP", 16.0)
            )));

        return dao;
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
}