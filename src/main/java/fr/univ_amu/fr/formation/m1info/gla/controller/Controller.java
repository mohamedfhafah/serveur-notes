package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.Main;
import fr.univ_amu.fr.formation.m1info.gla.data.*;
import fr.univ_amu.fr.formation.m1info.gla.model.Course;
import fr.univ_amu.fr.formation.m1info.gla.model.Student;
import fr.univ_amu.fr.formation.m1info.gla.model.Teacher;
import fr.univ_amu.fr.formation.m1info.gla.storage.*;
import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinJte;

import java.net.URI;
import java.nio.file.Path;
import java.util.*;

public class Controller {

    private final List<Teacher> teachers;
    private final List<Course> courses;
    private final List<Student> students;
    private InMemoryDAO<Integer, IntegerFactory, TeacherDTO> teacherDAO;
    private InMemoryDAO<Integer, IntegerFactory, CourseDTO> courseDAO;
    private InMemoryDAO<Integer, IntegerFactory, StudentDTO> studentDAO;
    private Javalin app;

    public Controller() {
        teachers = new ArrayList<>();
        courses = new ArrayList<>();
        students = new ArrayList<>();
        initJavalin();
        initDatabase();
        initRoutes();
    }

    /**
     * Add samples to the database (WARNING: only for testing purpose)
     */
    private void populate() {
        // Some teachers
        TeacherDTO t1 = new TeacherDTO(0, "Lacroix", "Albert");
        TeacherDTO t2 = new TeacherDTO(1, "Harry", "Berthe");
        TeacherDTO t3 = new TeacherDTO(2, "Oye", "Hildegarde");
        teacherDAO.create(t1);
        teacherDAO.create(t2);
        teacherDAO.create(t3);

        // Some courses
        CourseDTO c1 = new CourseDTO(0, "Programmation 1", "Base de la programmation", 6,
                "max(ET; 0.5*ET + 0.5*CC)", 0);
        CourseDTO c2 = new CourseDTO(1, "Programmation Unix", "Introduction à POSIX", 3,
                "max(ET; 0.8*ET + 0.2*TP)", 1);
        CourseDTO c3 = new CourseDTO(2, "Anglais", "Anglais scientifique", 3,
                "max(ET; 0.1*ET + 0.9*CC)", 2);
        courseDAO.create(c1);
        courseDAO.create(c2);
        courseDAO.create(c3);

        // Some students
        StudentDTO s1 = new StudentDTO(0, "Bidauchon", "Raymond", List.of(0, 1),
                Map.of(0, Map.of("ET", 10.0, "CC", 15.0),
                        1, Map.of("ET", 8.0, "TP", 12.0)));
        StudentDTO s2 = new StudentDTO(0, "Unel", "Sylvie", List.of(0, 2),
                Map.of(0, Map.of("ET", 14.0, "CC", 18.0),
                        2, Map.of("ET", 2.0, "TP", 8.0)));
        studentDAO.create(s1);
        studentDAO.create(s2);
    }

    private GradeDTO getStudentGradeDTO(StudentDTO studentDto) {
        StudentConvertor studentConvertor = new StudentConvertor(courses);
        GradeConvertor gradeConvertor = new GradeConvertor(teachers);
        Student student = studentConvertor.fromDTO(studentDto);
        var grade = student.computeGrades();
        return gradeConvertor.toDTO(grade);
    }

    private List<StudentDTO> findStudent(String name, String surname) {
        List<Student> foundStudent = students.stream().filter(e -> e.getName().contains(name)
                && e.getSurname().contains(surname)).toList();
        List<StudentDTO> studentDTOs = new ArrayList<>();
        StudentConvertor convertor = new StudentConvertor(courses);
        for (Student student : foundStudent) {
            studentDTOs.add(convertor.toDTO(student));
        }
        return studentDTOs;
    }

    List<CourseDTO> findCourse(String name) {
        List<Course> foundCourse = courses.stream().filter(e -> e.getName().contains(name)).toList();
        List<CourseDTO> courseDTOs = new ArrayList<>();
        CourseConvertor convertor = new CourseConvertor(teachers);
        for (Course course : foundCourse) {
            courseDTOs.add(convertor.toDTO(course));
        }
        return courseDTOs;
    }

    private void initJavalin() {
        try {
            URI templateDir = Objects.requireNonNull(Main.class.getResource("/templates/")).toURI();
            CodeResolver codeResolver = new DirectoryCodeResolver(Path.of(templateDir)); // This is the directory where your .jte files are located.
            TemplateEngine templateEngine = TemplateEngine.create(codeResolver, ContentType.Html); // Two choices: Plain or Html

            this.app = Javalin.create(config -> {
                config.fileRenderer(new JavalinJte(templateEngine));
                config.staticFiles.add("/public", Location.CLASSPATH);
            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void initDatabase() {
        this.teacherDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        this.courseDAO = new InMemoryDAO<>(new IntegerFactory(-1));
        this.studentDAO = new InMemoryDAO<>(new IntegerFactory(-1));

        populate();

        TeacherConvertor teacherConvertor = new TeacherConvertor();
        for (TeacherDTO teacherDto : teacherDAO.getAll()) {
            teachers.add(teacherConvertor.fromDTO(teacherDto));
        }

        CourseConvertor courseConvertor = new CourseConvertor(teachers);
        for (CourseDTO coursesDto : courseDAO.getAll()) {
            courses.add(courseConvertor.fromDTO(coursesDto));
        }

        StudentConvertor studentConvertor = new StudentConvertor(courses);
        for (StudentDTO studentDto : studentDAO.getAll()) {
            students.add(studentConvertor.fromDTO(studentDto));
        }
    }

    private void initRoutes() {
        this.app.post("/student/find", ctx -> {
            List<StudentDTO> listStudent = findStudent(ctx.formParam("name"), ctx.formParam("surname"));
            Map<String, Object> params = new HashMap<>();
            params.put("listStudents", listStudent);
            ctx.render("liststudents.jte", params);
        });

        this.app.get("/student/show", ctx -> {
            Integer id = Integer.parseInt(ctx.queryParam("id"));
            StudentDTO student = studentDAO.get(id).get();
            GradeDTO grades = getStudentGradeDTO(student);
            Map<String, Object> params = new HashMap<>();
            params.put("grades", grades);
            params.put("student", student);
            ctx.render("grades.jte", params);
        });

        this.app.post("/course/find", ctx -> {
            List<CourseDTO> listCourse = findCourse(ctx.formParam("name"));
            Map<String, Object> params = new HashMap<>();
            params.put("listCourses", listCourse);
            ctx.render("listcourses.jte", params);
        });

        this.app.get("/course/show", ctx -> {
            Integer id = Integer.parseInt(ctx.queryParam("id"));
            CourseDTO course = courseDAO.get(id).get();
            Map<String, Object> params = new HashMap<>();
            params.put("course", course);
            ctx.render("fillmarks.jte", params);
        });
    }

    public void start() {
        this.app.start();
    }

}
