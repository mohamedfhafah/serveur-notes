package fr.univ_amu.fr.formation.m1info.gla;

import fr.univ_amu.fr.formation.m1info.gla.config.ConfigurationManager;
import fr.univ_amu.fr.formation.m1info.gla.config.JavalinConfig;
import fr.univ_amu.fr.formation.m1info.gla.controller.CourseController;
import fr.univ_amu.fr.formation.m1info.gla.controller.StudentController;
import fr.univ_amu.fr.formation.m1info.gla.data.*;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.DataPopulator;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.service.CourseService;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import fr.univ_amu.fr.formation.m1info.gla.storage.InMemoryDAO;
import fr.univ_amu.fr.formation.m1info.gla.storage.IntegerFactory;
import io.javalin.Javalin;
import org.flywaydb.core.Flyway;

import java.sql.SQLException;
import java.util.List;

public class Main {

    public static void main(String[] args) throws SQLException {
        setupDatabase();
        var teacherDAO = new InMemoryDAO<Integer, IntegerFactory, TeacherDTO>(new IntegerFactory(-1));
        var courseDAO = new InMemoryDAO<Integer, IntegerFactory, CourseDTO>(new IntegerFactory(-1));
        var studentDAO = new InMemoryDAO<Integer, IntegerFactory, StudentDTO>(new IntegerFactory(-1));

        new DataPopulator(teacherDAO, courseDAO, studentDAO).populate();

        TeacherConvertor teacherConvertor = new TeacherConvertor();
        List<Teacher> teachers = teacherDAO.getAll().stream()
                .map(teacherConvertor::fromDTO).toList();

        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        List<Course> courses = courseDAO.getAll().stream()
                .map(courseConvertor::fromDTO).toList();

        CourseService courseService = new CourseService(courseDAO, studentDAO, teachers);
        StudentService studentService = new StudentService(studentDAO, courses, teachers);

        Javalin app = new JavalinConfig().getApp();
        new CourseController(app, courseService);
        new StudentController(app, studentService);

        app.start();

    }

    private static void setupDatabase() {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        ConfigurationManager.getProperty("db_url"),
                        ConfigurationManager.getProperty("db_username"),
                        ConfigurationManager.getProperty("db_password")
                ).load();
        flyway.migrate();
    }

}
