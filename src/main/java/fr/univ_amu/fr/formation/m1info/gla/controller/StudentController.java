package fr.univ_amu.fr.formation.m1info.gla.controller;

import fr.univ_amu.fr.formation.m1info.gla.data.GradeDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.service.StudentService;
import io.javalin.Javalin;
import io.javalin.http.NotFoundResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Legacy controller kept for reference.
 * Prefer using route handlers in fr.univ_amu.fr.formation.m1info.gla.view.handlers.
 */
@Deprecated
public class StudentController {
    private final Javalin app;
    private final StudentService service;

    public StudentController(Javalin app, StudentService service) {
        this.service = service;
        this.app = app;
        routes();
    }

    private void routes() {
        this.app.post("/student/find", ctx -> {
            List<StudentDTO> listStudent = service.findStudent(ctx.formParam("name"), ctx.formParam("surname"));
            Map<String, Object> params = new HashMap<>();
            params.put("listStudents", listStudent);
            ctx.render("liststudents.jte", params);
        });

        this.app.get("/student/show", ctx -> {
            Integer id = Integer.parseInt(ctx.queryParam("id"));
            StudentDTO student = service.getStudentById(id)
                    .orElseThrow(() -> new NotFoundResponse("Student not found with id: " + id));
            GradeDTO grades = service.getStudentGradeDTO(student);
            Map<String, Object> params = new HashMap<>();
            params.put("grades", grades);
            params.put("student", student);
            ctx.render("grades.jte", params);
        });
    }
}
