package fr.univ_amu.fr.formation.m1info.gla.view.handlers;

import fr.univ_amu.fr.formation.m1info.gla.controller.AppController;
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
 * Endpoints:
 * - POST /student/find (form params: name, surname) -> liststudents.jte
 * - GET /student/show?id=... -> grades.jte
 */
public class StudentRouteHandler implements RouteHandler {

    /**
     * Registers student routes on the provided Javalin instance.
     *
     * @param app Javalin app
     * @param controller application controller
     */
    @Override
    public void registerRoutes(Javalin app, AppController controller) {

        // Search students
        app.post("/student/find", ctx -> {
            String name = ctx.formParam("name");
            String surname = ctx.formParam("surname");
            List<StudentDTO> listStudent = controller.findStudents(name, surname);
            Map<String, Object> params = new HashMap<>();
            params.put("listStudents", listStudent);
            ctx.render("liststudents.jte", params);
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
