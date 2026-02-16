package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.view.RouteHandler;
import io.javalin.Javalin;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registers student-related HTTP routes and delegates to {@link AppController}.
 */
public class StudentRouteHandler implements RouteHandler {

    @Override
    public void registerRoutes(Javalin app, AppController controller) {

        // List all students (GET version)
        app.get("/student/find", ctx -> {
            List<StudentDTO> listStudent = controller.findStudents("", "");
            Map<String, Object> params = new HashMap<>();
            params.put("listStudents", listStudent);
            ctx.render("liststudents.jte", params);
        });

        // Search students (POST version)
        app.post("/student/find", ctx -> {
            String name = ctx.formParam("name");
            String surname = ctx.formParam("surname");
            List<StudentDTO> listStudent = controller.findStudents(name, surname);
            Map<String, Object> params = new HashMap<>();
            params.put("listStudents", listStudent);
            ctx.render("liststudents.jte", params);
        });

        // Show add student form
        app.get("/student/add", ctx -> {
            List<CourseDTO> allCourses = controller.getAllCourses();
            Map<String, Object> params = new HashMap<>();
            params.put("allCourses", allCourses);
            ctx.render("addstudent.jte", params);
        });

        // Create student
        app.post("/student/create", ctx -> {
            String name = ctx.formParam("name");
            String surname = ctx.formParam("surname");

            if (name == null || surname == null || name.isEmpty() || surname.isEmpty()) {
                throw new BadRequestResponse("Name and surname are required");
            }

            controller.createStudent(name, surname);
            ctx.redirect("/student/find");
        });

        // Show edit student form
        app.get("/student/edit", ctx -> {
            String idParam = ctx.queryParam("id");
            if (idParam == null) {
                throw new NotFoundResponse("Student ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            StudentDTO student = controller.getStudentById(id)
                .orElseThrow(() -> new NotFoundResponse("Student not found with id: " + id));

            List<CourseDTO> allCourses = controller.getAllCourses();

            Map<String, Object> params = new HashMap<>();
            params.put("student", student);
            params.put("allCourses", allCourses);
            ctx.render("editstudent.jte", params);
        });

        // Update student
        app.post("/student/update", ctx -> {
            String idParam = ctx.formParam("id");
            if (idParam == null) {
                throw new BadRequestResponse("Student ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            String name = ctx.formParam("name");
            String surname = ctx.formParam("surname");

            if (name == null || surname == null || name.isEmpty() || surname.isEmpty()) {
                throw new BadRequestResponse("Name and surname are required");
            }

            controller.updateStudent(id, name, surname);
            ctx.redirect("/student/find");
        });

        // Delete student
        app.post("/student/delete", ctx -> {
            String idParam = ctx.formParam("id");
            if (idParam == null) {
                throw new BadRequestResponse("Student ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            controller.deleteStudent(id);
            ctx.redirect("/student/find");
        });

        // Show student details and grades
        app.get("/student/show", ctx -> {
            String idParam = ctx.queryParam("id");
            if (idParam == null) {
                throw new NotFoundResponse("Student ID is missing");
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                throw new BadRequestResponse("ID must be a number");
            }

            StudentDTO student = controller.getStudentById(id)
                .orElseThrow(() -> new NotFoundResponse("Student not found with id: " + id));

            GradeDTO grades = controller.getStudentGrades(student);

            Map<String, Object> params = new HashMap<>();
            params.put("grades", grades);
            params.put("student", student);
            ctx.render("grades.jte", params);
        });
    }
}